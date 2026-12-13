package kidstyle.qa
import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as W
import com.kms.katalon.core.model.FailureHandling as FH
import com.kms.katalon.core.testobject.TestObject
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import org.openqa.selenium.By
import org.openqa.selenium.Keys

class ReceiptChecks extends InventoryChecks {
  TestObject rs(){css("input[placeholder='Tìm theo mã phiếu hoặc tên NCC...']")}
  TestObject rr(String code){x("//table[thead//th[normalize-space(.)='Mã phiếu']]//tbody/tr[td[1]/a[normalize-space(.)='"+code+"']]")}
  TestObject rn(String name){x("//table[thead//th[normalize-space(.)='Mã phiếu']]//tbody/tr[td[3][normalize-space(.)='"+name+"']]")}
  TestObject rrows(){x("//table[thead//th[normalize-space(.)='Mã phiếu']]//tbody/tr")}
  TestObject nccSelect(){x("//div[label[normalize-space(.)='Nhà cung cấp']]/select")}
  TestObject lineInput(int row,int col){x("//table[thead//th[normalize-space(.)='SL']]//tbody/tr["+row+"]/td["+col+"]/input")}
  TestObject lineSelect(int row,int col){x("//table[thead//th[normalize-space(.)='SL']]//tbody/tr["+row+"]/td["+col+"]/select")}
  long money(String v){Long.parseLong(v.replaceAll('[^0-9]',''))}
  List cellsOf(TestObject obj){visible(obj);W.findWebElement(obj,5).findElements(By.tagName('td')).collect{it.text}}
  void receiptPage(){W.navigateToUrl(base+'/admin/stock-receipts');visible(rs());W.waitForElementNotPresent(x("//p[normalize-space(.)='Đang tải...']"),15)}
  void rsearch(String query){
    receiptPage();type(rs(),query);click(b('Lọc'));W.waitForElementNotPresent(x("//p[normalize-space(.)='Đang tải...']"),15)
  }
  void seedReceipts(){
    rsearch('QA-NHAP-00')
    [['QA-NHAP-001','Xưởng may mẫu An'],['QA-NHAP-002','Xưởng may mẫu Bình'],['QA-NHAP-003','Nhà cung cấp giày mẫu C']].each{v->
      def c=cellsOf(rr(v[0]));assert c[2]==v[1];assert c[6]=='Đã nhập'
    }
    assert W.findWebElements(rrows(),5).size()==3
  }
  void detail(String code){rsearch(code);visible(rr(code));click(x("//a[normalize-space(.)='"+code+"']"));visible(x("//h1[normalize-space(.)='Phiếu nhập "+code+"']"));visible(x("//table[thead//th[normalize-space(.)='Thành tiền']]//tbody/tr"))}
  long verifyDetail(String supplier,String product=null,int count=-1,long expected=-1){
    def supplierValue=x("//div[div[normalize-space(.)='Nhà cung cấp']]/div[2]")
    visible(supplierValue);W.verifyEqual(W.getText(supplierValue),supplier)
    def rs=W.findWebElements(x("//table[thead//th[normalize-space(.)='Thành tiền']]//tbody/tr"),5)
    assert rs.size()>0;if(count>=0)assert rs.size()==count
    long sum=0;int qty=0
    rs.each{r->def c=r.findElements(By.tagName('td')).collect{it.text};if(product)assert c[1]==product;long q=money(c[4]);assert q>0;long line=money(c[5])*q;assert money(c[6])==line;sum+=line;qty+=q}
    W.verifyEqual(num(x("//div[div[normalize-space(.)='Tổng giá trị']]/div[2]")),sum)
    def ft=W.findWebElement(x("//table[thead//th[normalize-space(.)='Thành tiền']]//tfoot/tr"),5).findElements(By.tagName('td')).collect{it.text}
    assert money(ft[1])==qty;assert money(ft[2])==sum
    if(expected>=0)assert sum==expected
    return sum
  }
  void newReceipt(String supplier,String marker){
    W.navigateToUrl(base+'/admin/stock-receipts/new');visible(b('Thêm sản phẩm'));visible(nccSelect())
    if(supplier){W.waitForElementPresent(x("//div[label[normalize-space(.)='Nhà cung cấp']]/select/option[normalize-space(.)='"+supplier+"']"),20);W.selectOptionByLabel(nccSelect(),supplier,false)}
    else{W.verifyEqual(value(nccSelect()),'');W.verifyEqual(value(css("input[placeholder='Hoặc nhập tên NCC tự do...']")),'')}
    type(css("textarea[placeholder='VD: Lô hàng tháng 5, hợp đồng AB-2026-001']"),marker)
  }
  void setNumber(TestObject t,int val){
    visible(t);W.sendKeys(t,Keys.chord(Keys.CONTROL,'a'));W.sendKeys(t,val.toString());W.verifyEqual(new BigDecimal(value(t)).intValueExact(),val)
  }
  void addLine(String key,int row,String size,String color,int qty,int cost){
    click(b('Thêm sản phẩm'));type(css("input[placeholder='Tìm theo tên hoặc SKU...']"),key)
    click(x("//button[.//div[contains(normalize-space(.),'"+key+" · Tồn:')]]"))
    W.selectOptionByLabel(lineSelect(row,3),size,false);W.selectOptionByLabel(lineSelect(row,4),color,false)
    setNumber(lineInput(row,5),qty);setNumber(lineInput(row,6),cost)
  }
  String submitReceipt(String supplier,int qty,long expected,int count){
    click(b('Lưu phiếu nhập'))
    def toast=x("//*[contains(@class,'admin-ui-toast') and contains(normalize-space(.),'Đã tạo phiếu nhập NHAP-')]//span[contains(normalize-space(.),'Đã tạo phiếu nhập NHAP-')]")
    visible(toast);def m=W.getText(toast)=~ /NHAP-[0-9]{8}-[0-9]+/;assert m.find();String code=m.group()
    rsearch(code);def c=cellsOf(rr(code));assert c[2]==(supplier?:'—');assert money(c[3])==count;assert money(c[4])==qty;assert money(c[5])==expected;assert c[6]=='Đã nhập';assert W.findWebElements(rrows(),5).size()==1
    return code
  }
  void noReceipt(String supplier){rsearch(supplier);visible(x("//p[normalize-space(.)='Chưa có phiếu nhập nào.']"));W.verifyElementNotPresent(rn(supplier),2)}
  void checkStock(String key,int expected,Map pairs){
    inv();filter(key);W.verifyEqual(stock(key),expected)
    if(!pairs.isEmpty()){def vv=vrows(key);W.verifyEqual(total(vv),expected);pairs.each{k,v->def p=k.split(' / ');W.verifyEqual(pair(vv,p[0],p[1]),v)}}
  }
  void cancelReceipt(String code,String reason){
    detail(code);click(b('Hủy phiếu'));click(x("//div[@role='dialog']//button[normalize-space(.)='Hủy phiếu']"))
    W.waitForAlert(10);W.setAlertText(reason);W.acceptAlert()
    visible(x("//span[normalize-space(.)='Đã hủy']"));W.verifyElementNotPresent(b('Hủy phiếu'),2)
    visible(x("//*[not(*) and contains(normalize-space(.),'[Đã hủy] "+reason+"')]"))
  }
  void rollbackHistory(String id,String code,String reason,int before,int after){
    W.navigateToUrl(base+'/admin/inventory/history?productId='+id)
    def obj=x("//article[contains(@class,'inventory-history-entry') and .//p[contains(normalize-space(.),'Hủy phiếu nhập "+code+"')]]")
    visible(obj);def rows=W.findWebElements(obj,5);assert rows.size()==1
    def e=rows[0];assert e.text.contains('Xuất hàng');assert e.text.contains(before+' → '+after);assert e.text.contains(reason)
    W.takeScreenshot()
  }
  @Keyword
  void runReceipt(int tc){
    System.setProperty('kidstyle.qa.keepAdminBrowser','true')
    try{W.callTestCase(findTestCase('TS_01_Admin_Login/TC-01-01_DangNhapHopLe'),[:],FH.STOP_ON_FAILURE)}finally{System.clearProperty('kidstyle.qa.keepAdminBrowser')}
    String suffix=UUID.randomUUID().toString().substring(0,8).toUpperCase()
    String key='QA-FX-TS07-'+suffix;String product='Áo QA phiếu nhập '+suffix
    String supplier='Xưởng QA TS07 '+suffix;String skey='QA-FX-NCC07-'+suffix
    String marker='QA-TS07-'+tc+'-'+suffix
    def sup=new SupplierChecks()
    boolean madeSupplier=false;Map fixture=null;boolean receiptAttempted=false
    try{
      W.maximizeWindow()
      if(tc==1){seedReceipts();W.takeScreenshot();return}
      if(tc==2){detail('QA-NHAP-001');long sum=verifyDetail('Xưởng may mẫu An');assert sum>0;visible(x("//table//tbody/tr[td[2][normalize-space(.)='Áo thun cotton bé trai'] and td[3][normalize-space(.)='110'] and td[4][normalize-space(.)='Trắng']]"));W.takeScreenshot();return}
      if(tc!=9){QaFixtures.supplier(skey,supplier);madeSupplier=true}
      fixture=QaFixtures.product(key,product,0,100000,'draft',tc==4?['110','120']:['110']);String id=fixture.id
      int t=0
      String code=null
      if(tc in [10,11,12]){code=QaFixtures.receipt(fixture,skey,supplier,marker);receiptAttempted=true}
      else {
      newReceipt(tc==9?null:supplier,marker)
      if(tc==5){
        W.verifyElementNotClickable(b('Lưu phiếu nhập'));W.takeScreenshot();noReceipt(supplier);checkStock(key,t,[:]);return
      }
      if(tc in [6,7,8]){
        addLine(key,1,'110','Trắng',tc==6?0:tc==7?-1:2,tc==8?-5000:60000)
        click(b('Lưu phiếu nhập'));def err=tc==8?'đơn giá âm':'Số lượng phải là số nguyên lớn hơn 0'
        visible(x("//*[contains(@class,'admin-ui-toast') and contains(normalize-space(.),'"+err+"')]"))
        visible(b('Lưu phiếu nhập'));W.takeScreenshot();noReceipt(supplier);checkStock(key,t,[:]);return
      }
      if(tc==4){
        addLine(key,1,'110','Trắng',2,50000);addLine(key,2,'120','Trắng',3,60000)
        W.verifyEqual(num(x("//table[thead//th[normalize-space(.)='SL']]//tfoot/tr/td[3]")),280000L)
      }else{addLine(key,1,'110','Trắng',5,60000);W.verifyEqual(num(x("//table[thead//th[normalize-space(.)='SL']]//tfoot/tr/td[3]")),300000L)}
      receiptAttempted=true
      code=submitReceipt(tc==9?null:supplier,5,tc==4?280000:300000,tc==4?2:1)
      }
      detail(code);verifyDetail(tc==9?'—':supplier,product,tc==4?2:1,tc==4?280000:300000)
      if(tc==9){W.comment('NCC là tùy chọn theo form và backend; phiếu lưu với NCC trống, hiển thị —.')}
      if(tc==10){rsearch(supplier);visible(rr(code));assert W.findWebElements(rrows(),5).size()==1;detail(code);verifyDetail(supplier,product,1,300000)}
      checkStock(key,t+5,tc==4?['110 / Trắng':2,'120 / Trắng':3]:['110 / Trắng':5])
      if(tc in [11,12]){
        String reason='QA hủy '+suffix
        cancelReceipt(code,reason);checkStock(key,t,['110 / Trắng':0]);rollbackHistory(id,code,reason,t+5,t)
        detail(code);visible(x("//span[normalize-space(.)='Đã hủy']"));W.verifyElementNotPresent(b('Hủy phiếu'),2);verifyDetail(supplier,product,1,300000)
        if(tc==12){rsearch(code);assert cellsOf(rr(code))[6]=='Đã hủy';W.verifyElementNotPresent(x("//tr[td[1]/a[normalize-space(.)='"+code+"']]/td[last()]/button"),2);checkStock(key,t,['110 / Trắng':0]);rollbackHistory(id,code,reason,t+5,t)}
      }
      W.takeScreenshot()
    }finally{
      try{
        if(fixture && !receiptAttempted)QaFixtures.removeProduct(fixture)
        if(madeSupplier && !receiptAttempted)QaFixtures.removeSupplier(skey)
        if(receiptAttempted){W.comment('Giữ sản phẩm QA ở trạng thái bản nháp và chứng từ/lịch sử để truy vết: '+key)}
      }finally{W.closeBrowser()}
    }
  }
}
