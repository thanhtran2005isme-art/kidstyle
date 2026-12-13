package kidstyle.qa
import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as W
import com.kms.katalon.core.model.FailureHandling as FH
import com.kms.katalon.core.testobject.TestObject
import org.openqa.selenium.By
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

class ReportChecks extends MarketingChecks {
  TestObject period(){css('.reports-period-select')}
  TestObject kpi(String label){x("//article[contains(@class,'reports-kpi-card') and .//span[normalize-space(.)='"+label+"']]//strong")}
  String today(){LocalDate.now().toString()}
  String utc(String day){LocalDate.parse(day).atStartOfDay(ZoneId.systemDefault()).withZoneSameInstant(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern('yyyy-MM-dd HH:mm:ss'))}
  String whereRange(String first,String last){
    String end=LocalDate.parse(last).plusDays(1).toString()
    "NgayTao >= "+QaFixtures.q(utc(first))+" AND NgayTao < "+QaFixtures.q(utc(end))
  }
  Map expected(String first,String last){
    String where=whereRange(first,last)
    def totals=QaFixtures.sql("SELECT COALESCE(SUM(CASE WHEN TrangThai='completed' THEN TongTien ELSE 0 END),0),COUNT(*) FROM DonHang WHERE "+where+";").split('\t')
    long qty=Long.parseLong(QaFixtures.sql("SELECT COALESCE(SUM(c.SoLuong),0) FROM ChiTietDonHang c JOIN DonHang d ON d.Id=c.DonHangId WHERE d.TrangThai='completed' AND d."+where.replace(' AND NgayTao',' AND d.NgayTao')+";"))
    Map states=['pending':0L,'confirmed':0L,'shipping':0L,'completed':0L,'cancelled':0L]
    String data=QaFixtures.sql("SELECT TrangThai,COUNT(*) FROM DonHang WHERE "+where+" GROUP BY TrangThai;")
    if(data)data.readLines().each{line->def bits=line.split('\t');states[bits[0]]=Long.parseLong(bits[1])}
    [revenue:Long.parseLong(totals[0]),orders:Long.parseLong(totals[1]),qty:qty,states:states]
  }
  void dateValue(TestObject t,String date){
    visible(t);W.executeJavaScript("const e=arguments[0];Object.getOwnPropertyDescriptor(HTMLInputElement.prototype,'value').set.call(e,arguments[1]);e.dispatchEvent(new Event('input',{bubbles:true}));e.dispatchEvent(new Event('change',{bubbles:true}));",[W.findWebElement(t,5),date]);W.verifyEqual(value(t),date)
  }
  void ready(){
    visible(css('.reports-hero-grid'))
    W.waitForElementNotPresent(css('.reports-loading'),45)
    visible(css(".reports-hero-grid[aria-busy='false']"))
    W.verifyElementNotPresent(css('.reports-load-error'),1)
  }
  void report(){go('/admin/reports',period());ready()}
  void range(String first,String last){
    W.selectOptionByValue(period(),'custom',false)
    dateValue(css("input[aria-label='Từ ngày']"),first);dateValue(css("input[aria-label='Đến ngày']"),last);click(b('Áp dụng'))
    visible(x("//div[contains(@class,'reports-hero-copy')]/p[normalize-space(.)='"+first+" – "+last+"']"))
    ready()
  }
  long revenue(){num(kpi('Doanh thu'))}
  void reconcile(Map e){
    W.verifyEqual(revenue(),e.revenue);W.verifyEqual(num(kpi('Đơn hàng')),e.orders)
    W.verifyEqual(num(x("//div[contains(@class,'reports-focus-stats')]/div[span[normalize-space(.)='Sản phẩm đã bán']]/strong")),e.qty)
    e.states.each{state,count->W.verifyEqual(num(css(".reports-status-detail tr[data-status='"+state+"'] td:last-child")),count)}
    W.comment('Report reconciled: '+e)
  }
  Map fixture(String state,int qty=1){
    String suffix=nonce()
    Map p=QaFixtures.product('QA-FX-REPORT-'+suffix,'Áo QA báo cáo '+suffix,12)
    try{
      Map a=QaFixtures.account(newAccount())
      Map o=QaFixtures.order(a,p,qty,state)
      // The existing SQL fixture helper defaults to DB server local timestamp; set explicit UTC only on this exact new QA order.
      QaFixtures.sql("UPDATE DonHang SET NgayTao=UTC_TIMESTAMP() WHERE Id="+o.id+" AND MaDonHang="+QaFixtures.q(o.code)+" AND GhiChu='QA-FX';")
      return o+[p:p]
    }finally{QaFixtures.hide(p)}
  }
  void compareOrders(Map e,String first,String last){
    ordersPage()
    dateValue(x("//label[contains(@class,'orders-date-shell')][span[normalize-space(.)='Từ ngày']]/input"),first)
    dateValue(x("//label[contains(@class,'orders-date-shell')][span[normalize-space(.)='Đến ngày']]/input"),last)
    visible(x("//div[contains(@class,'orders-table-toolbar-copy')]/h2[starts-with(normalize-space(.),'Hiển thị "+e.orders+" /')]"))
    Map actual=['pending':0L,'confirmed':0L,'shipping':0L,'completed':0L,'cancelled':0L]
    if(e.orders>0)W.findWebElements(orows(),10).each{row->
      String state=row.findElement(By.cssSelector('.status-select')).getAttribute('value');assert actual.containsKey(state);actual[state]=actual[state]+1L
    }
    W.verifyEqual(actual,e.states)
  }
  @Keyword
  void runReport(int tc){
    adminLogin()
    List fixtures=[]
    String day=today();String previous=LocalDate.now().minusDays(1).toString()
    try{
      QaFixtures.guard()
      switch(tc){
        case 1:
          report();W.selectOptionByValue(period(),'today',false);ready()
          assert W.findWebElements(css('.reports-kpi-card strong'),5).size()==4
          assert W.findWebElements(css('.reports-kpi-card strong'),5).every{it.text==~ /[0-9.,\s₫đ]+/ && !it.text.contains('NaN')}
          reconcile(expected(day,day));break
        case 2:
          report();range(day,day);Map before=expected(day,day);reconcile(before)
          def completed=fixture('completed',2);fixtures.add(completed);def pending=fixture('pending');fixtures.add(pending)
          report();range(day,day);Map after=expected(day,day);reconcile(after);W.verifyEqual(after.revenue,before.revenue+completed.total);W.verifyEqual(after.orders,before.orders+2L)
          compareOrders(after,day,day);break
        case 3:
          report();range(day,day);Map before=expected(day,day);reconcile(before)
          def cancelled=fixture('cancelled');fixtures.add(cancelled)
          report();range(day,day);Map after=expected(day,day);reconcile(after);W.verifyEqual(after.revenue,before.revenue);W.verifyEqual(after.states.cancelled,before.states.cancelled+1L);break
        case 4:
          report();range(previous,previous);Map prev=expected(previous,previous);reconcile(prev)
          range(day,day);Map before=expected(day,day);reconcile(before)
          def completed=fixture('completed');fixtures.add(completed)
          report();range(day,day);Map after=expected(day,day);reconcile(after);W.verifyEqual(after.revenue,before.revenue+completed.total)
          range(previous,previous);reconcile(prev);break
        case 5:
          report();range(day,day);Map before=expected(day,day);reconcile(before)
          dateValue(css("input[aria-label='Từ ngày']"),day);dateValue(css("input[aria-label='Đến ngày']"),previous);click(b('Áp dụng'))
          visible(css('.reports-range-error'));assert W.getText(css('.reports-range-error')).contains('Khoảng ngày không hợp lệ')
          visible(x("//div[contains(@class,'reports-hero-copy')]/p[normalize-space(.)='"+day+" – "+day+"']"));reconcile(before);break
        case 6:
          ['pending','completed','cancelled'].each{s->fixtures.add(fixture(s))}
          report();range(day,day);Map e=expected(day,day);reconcile(e);compareOrders(e,day,day);break
        case 7:
          def completed=fixture('completed',2);fixtures.add(completed)
          report();range(day,day);reconcile(expected(day,day))
          def row=x("//article[contains(@class,'reports-table-panel') and .//h3[normalize-space(.)='Top sản phẩm bán chạy']]//tr[td[1][normalize-space(.)='"+completed.product+"']]")
          visible(row);def cells=W.findWebElement(row,5).findElements(By.tagName('td'));W.verifyEqual(money(cells[1].text),2L);W.verifyEqual(money(cells[2].text),completed.subtotal);break
        case 8:
          def shipping=fixture('shipping');fixtures.add(shipping)
          report();range(day,day);Map before=expected(day,day);reconcile(before)
          advance(shipping.code,'completed');report();range(day,day);Map after=expected(day,day);reconcile(after);W.verifyEqual(after.revenue,before.revenue+shipping.total)
          W.refresh();ready();range(day,day);reconcile(after);break
        default: assert false:'Unknown TS13 case'
      }
      W.takeScreenshot()
    }finally{
      try{
        fixtures.each{o->orderSearch(o.code);if(W.verifyElementPresent(orow(o.code),2,FH.OPTIONAL)&&orderState(o.code) in ['pending','confirmed'])advance(o.code,'cancelled')}
      }finally{W.closeBrowser()}
    }
  }
}
