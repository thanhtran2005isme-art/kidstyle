package kidstyle.qa
import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as W
import com.kms.katalon.core.model.FailureHandling as FH
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.util.KeywordUtil
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import org.openqa.selenium.By

class InventoryChecks extends ProductChecks {
  TestObject ir(String key){x("//table[contains(@class,'inventory-ops-table')]//tr[td/code[normalize-space(.)='"+key+"']]")}
  TestObject isearch(){css('.inventory-ops-search input')}
  TestObject b(String label){x("//button[normalize-space(.)='"+label+"']")}
  void inv(){W.navigateToUrl(base+'/admin/inventory');visible(css('.inventory-ops-table tbody tr'))}
  void filter(String key){type(isearch(),key);visible(ir(key))}
  int stock(String key){visible(ir(key));Integer.parseInt(W.findWebElement(ir(key),5).findElement(By.cssSelector('.inventory-ops-stock-number')).text)}
  List vrows(String key){
    click(x("//tr[td/code[normalize-space(.)='"+key+"']]//button[@title='Xem tồn theo size/màu']"))
    visible(x("//h3[normalize-space(.)='Tồn kho theo biến thể']"))
    visible(x("//table[thead//th[normalize-space(.)='Giá vốn TB']]//tbody/tr"))
    def out=W.findWebElements(x("//table[thead//th[normalize-space(.)='Giá vốn TB']]//tbody/tr"),5).collect{r->r.findElements(By.tagName('td')).collect{it.text}}
    click(x("//h3[normalize-space(.)='Tồn kho theo biến thể']/following-sibling::button"));return out
  }
  int pair(List vv,String s='110',String c='Trắng'){def rr=vv.findAll{it[0]==s&&it[1]==c};assert rr.size()==1;Integer.parseInt(rr[0][2])}
  int total(List vv){vv.collect{Integer.parseInt(it[2])}.sum() as int}
  void openAdjust(String key){
    click(x("//tr[td/code[normalize-space(.)='"+key+"']]//button[@title='Xem tồn theo size/màu']"))
    click(x("//table[thead//th[normalize-space(.)='Giá vốn TB']]//tbody/tr[td[1][normalize-space(.)='110'] and td[2][normalize-space(.)='Trắng']]//button[normalize-space(.)='Điều chỉnh']"))
    visible(css('#stock-adjust-amount'))
  }
  void adjust(String key,String mode,int amount,String reason,String error=null){
    openAdjust(key)
    W.selectOptionByValue(css('#stock-adjust-mode'),mode,false)
    type(css('#stock-adjust-amount'),amount.toString())
    type(css('#stock-adjust-reason'),reason)
    click(b('Lưu điều chỉnh'))
    if(error){
      def msg=css("section[aria-label='Điều chỉnh tồn biến thể'] [role='alert']")
      visible(msg);assert W.getText(msg).contains(error)
      W.takeScreenshot()
      click(x("//section[@aria-label='Điều chỉnh tồn biến thể']//button[normalize-space(.)='Hủy']"))
    }else{
      W.waitForElementNotPresent(css('#stock-adjust-amount'),20)
      W.verifyElementNotPresent(css('#stock-adjust-amount'),2)
    }
    click(x("//h3[normalize-space(.)='Tồn kho theo biến thể']/following-sibling::button"))
  }
  List movementRows(String id,String reason){
    W.navigateToUrl(base+'/admin/inventory/history?productId='+id)
    def search=css("input[placeholder='Tên sản phẩm, SKU, ghi chú hoặc người thao tác...']")
    visible(search);type(search,reason)
    W.waitForElementNotPresent(x("//h3[normalize-space(.)='Đang tải lịch sử']"),10,FH.OPTIONAL)
    def match=x("//article[contains(@class,'inventory-history-entry') and .//p[contains(normalize-space(.),'"+reason+"')]]")
    return W.verifyElementPresent(match,3,FH.OPTIONAL) ? W.findWebElements(match,5) : []
  }
  void verifyMovement(String id,String reason,String label,int before,int after,int qty){
    def rows=movementRows(id,reason)
    assert rows.size()==1:'Expected exactly one inventory movement for '+reason
    def e=rows[0]
    assert e.text.contains(label);assert e.text.contains(before+' → '+after)
    assert e.text.contains('Size 110 / Màu Trắng');assert e.text.contains(reason)
    assert e.findElement(By.cssSelector('.inventory-history-entry-time')).text==~ /.*[0-9]{2}:[0-9]{2}.*/
    assert e.findElements(By.cssSelector('.inventory-history-metric strong'))[2].text==qty.toString()
    W.takeScreenshot()
  }
  String receipt(String key,String unique,int qty){
    W.navigateToUrl(base+'/admin/stock-receipts/new')
    visible(b('Thêm sản phẩm'));type(css("input[placeholder='Hoặc nhập tên NCC tự do...']"),unique)
    type(css("textarea[placeholder='VD: Lô hàng tháng 5, hợp đồng AB-2026-001']"),'QA '+unique)
    click(b('Thêm sản phẩm'));type(css("input[placeholder='Tìm theo tên hoặc SKU...']"),key)
    click(x("//button[.//div[contains(normalize-space(.),'"+key+" · Tồn:')]]"))
    def table="//table[thead//th[normalize-space(.)='SL']]//tbody/tr"
    W.selectOptionByLabel(x(table+"/td[3]/select"),'110',false)
    W.selectOptionByLabel(x(table+"/td[4]/select"),'Trắng',false)
    type(x(table+"/td[5]/input"),qty.toString());type(x(table+"/td[6]/input"),'50000')
    click(b('Lưu phiếu nhập'))
    visible(css("input[placeholder='Tìm theo mã phiếu hoặc tên NCC...']"))
    type(css("input[placeholder='Tìm theo mã phiếu hoặc tên NCC...']"),unique)
    def rr=x("//tr[td[3][normalize-space(.)='"+unique+"']]")
    visible(rr);def cells=W.findWebElement(rr,5).findElements(By.tagName('td'))
    assert cells[4].text==qty.toString();assert cells[5].text.replaceAll('[^0-9]','')==(qty*50000).toString()
    String number=cells[0].text;assert number
    return number
  }
  void history(String key,String id,String number,int before,int after,int qty){
    W.navigateToUrl(base+'/admin/inventory/history?productId='+id)
    def obj=x("//article[contains(@class,'inventory-history-entry') and .//p[contains(normalize-space(.),'Phiếu nhập "+number+"')]]")
    visible(obj);def rr=W.findWebElements(obj,5);assert rr.size()==1:'Duplicate receipt movement'
    def e=rr[0];assert e.text.contains('Nhập hàng');assert e.text.contains(before+' → '+after);assert e.text.contains('+'+qty);assert e.text.contains('Size 110 / Màu Trắng')
    assert e.findElement(By.cssSelector('.inventory-history-entry-time')).text==~ /.*[0-9]{2}:[0-9]{2}.*/
    type(css("input[placeholder='Tên sản phẩm, SKU, ghi chú hoặc người thao tác...']"),number);visible(obj)
    assert W.findWebElements(css('.inventory-history-entry'),5).size()==1
    W.takeScreenshot()
  }
  @Keyword
  void runInventory(int tc){
    System.setProperty('kidstyle.qa.keepAdminBrowser','true')
    try{W.callTestCase(findTestCase('TS_01_Admin_Login/TC-01-01_DangNhapHopLe'),[:],FH.STOP_ON_FAILURE)}finally{System.clearProperty('kidstyle.qa.keepAdminBrowser')}
    String suffix=UUID.randomUUID().toString().substring(0,8)
    String key='QA-FX-TS05-'+suffix.toUpperCase();String name='Áo QA tồn kho '+suffix
    Map fixture=null
    try{
      W.maximizeWindow()
      if(tc==1){
        // Remove only the proven orphan fixture left by the old TS04 SKU-case mismatch.
        String orphan='QA-TS04-CB2C574D'
        list();search(orphan)
        if(W.verifyElementPresent(row(orphan),2,FH.OPTIONAL)){
          assert W.findWebElement(row(orphan),5).text.contains('QA linked cb2c574d'):'Unexpected fixture; refuse cleanup'
          deleteRow(orphan)
          W.comment('Removed isolated orphan fixture from execution 20261213_070849')
        }
      }
      inv()
      switch(tc){
        case 1:
          filter('QA-KS-001');assert W.findWebElement(ir('QA-KS-001'),5).text.contains('Áo thun cotton bé trai');int t=stock('QA-KS-001');List v=vrows('QA-KS-001');W.verifyEqual(t,total(v));W.comment('Baseline tài liệu 36; tồn thực tế='+t+' (đối chiếu tổng 6 biến thể sau các giao dịch QA trước).');break
        case 2:
          filter('QA-KS-001');int t=stock('QA-KS-001');List v=vrows('QA-KS-001');assert v.size()==6;assert v.collect{it[0]+' / '+it[1]}.toSet()==['100 / Trắng','110 / Trắng','120 / Trắng','100 / Xanh dương','110 / Xanh dương','120 / Xanh dương'].toSet();assert v.every{Integer.parseInt(it[2])>=0};W.verifyEqual(total(v),t);break
        case 3:
          int count=W.findWebElements(css('.inventory-ops-table tbody tr'),5).size();filter('QA-KS-012');assert W.findWebElement(ir('QA-KS-012'),5).text.contains('Giày vải trẻ em');W.verifyEqual(stock('QA-KS-012'),4);W.verifyEqual(W.findWebElements(css('.inventory-ops-table tbody tr'),5).size(),1);W.sendKeys(isearch(),org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL,'a'));W.sendKeys(isearch(),org.openqa.selenium.Keys.BACK_SPACE.toString());W.verifyEqual(value(isearch()),'');visible(ir('QA-KS-001'));W.verifyEqual(W.findWebElements(css('.inventory-ops-table tbody tr'),5).size(),count);break
        case 4:
          W.navigateToUrl(base+'/admin/inventory/alerts');visible(css('.inventory-threshold-summary .alert-threshold-chip.info'));long threshold=num(css('.inventory-threshold-summary .alert-threshold-chip.info'));visible(x("//div[contains(concat(' ',normalize-space(@class),' '),' alert-item ') and .//span[normalize-space(.)='QA-KS-012']]"));def entries=W.findWebElements(css('.alert-item'),5);assert entries.every{Integer.parseInt(it.findElement(By.cssSelector('.stock-number-large')).text)<=threshold};W.verifyEqual(num(x("//div[contains(concat(' ',normalize-space(@class),' '),' alert-item ') and .//span[normalize-space(.)='QA-KS-012']]//span[contains(@class,'stock-number-large')]")),4L);break
        case 5: case 6: case 7: case 8: case 9: case 10: case 11: case 12:
          fixture=QaFixtures.product(key,name,6,100000);String id=fixture.id
          inv();filter(key);int t=stock(key);List before=vrows(key);int pv=pair(before);W.verifyEqual(total(before),t);W.verifyEqual(t,6);W.verifyEqual(pv,6)
          if(tc<=11){
            String mode=tc==5||tc==8||tc==11?'import':tc==6||tc==9?'export':'set'
            int amount=tc==5||tc==11?5:tc==6?3:tc==7?10:tc==8?-2:tc==9?pv+1:0
            String reason='QA-TS05-'+tc+'-'+suffix
            String error=tc==8?'Số lượng phải là số nguyên không âm':tc==9?'Không đủ tồn kho biến thể':null
            adjust(key,mode,amount,reason,error)
            inv();filter(key);int expected=error?t:mode=='import'?t+amount:mode=='export'?t-amount:amount
            W.verifyEqual(stock(key),expected);List after=vrows(key);W.verifyEqual(total(after),expected);W.verifyEqual(pair(after),expected)
            if(error){assert movementRows(id,reason).isEmpty():'Rejected operation must not create history'}
            else{verifyMovement(id,reason,mode=='import'?'Nhập hàng':mode=='export'?'Xuất hàng':'Đặt lại tồn',t,expected,Math.abs(expected-t))}
            if(tc==10){
              W.navigateToUrl(base+'/admin/inventory/alerts')
              def alert=x("//div[contains(concat(' ',normalize-space(@class),' '),' alert-item ') and .//span[normalize-space(.)='"+key+"']]")
              visible(alert);assert W.findWebElement(alert,5).findElement(By.cssSelector('.stock-number-large')).text=='0'
              customer(id,name,100000);W.verifyElementNotClickable(css('.pd-actions .pd-add-cart'));W.verifyElementNotClickable(css('.pd-secondary-actions .pd-add-cart'));W.takeScreenshot()
            }
            break
          }
          if(tc==12){customer(id,name,100000);click(x("//button[contains(@class,'pd-color-swatch') and normalize-space(.)='Trắng']"));def size=x("//button[contains(@class,'pd-size-btn') and normalize-space(.)='110']");visible(size);if(pv==0)W.verifyElementNotClickable(size);else W.verifyEqual(W.getAttribute(size,'title'),'Còn '+pv+' cái')}
          String number=receipt(key,'QA-TS05-NCC-'+suffix,2)
          inv();filter(key);W.verifyEqual(stock(key),t+2);List after=vrows(key);W.verifyEqual(total(after),t+2);W.verifyEqual(pair(after),pv+2)
          history(key,id,number,t,t+2,2)
          if(tc==12){customer(id,name,100000);click(x("//button[contains(@class,'pd-color-swatch') and normalize-space(.)='Trắng']"));def size=x("//button[contains(@class,'pd-size-btn') and normalize-space(.)='110']");visible(size);W.verifyEqual(W.getAttribute(size,'title'),'Còn '+(pv+2)+' cái');click(size);W.verifyElementClickable(size);W.takeScreenshot()}
          // Preserve the QA receipt and movement for traceability. Hide the isolated product after test.
          break
        default: assert false:'Unknown TS05 case'
      }
    }finally{
      try{QaFixtures.hide(fixture)}finally{W.closeBrowser()}
    }
  }
}
