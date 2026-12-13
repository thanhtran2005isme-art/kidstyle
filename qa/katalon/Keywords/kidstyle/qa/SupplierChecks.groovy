package kidstyle.qa
import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as W
import com.kms.katalon.core.model.FailureHandling as FH
import com.kms.katalon.core.testobject.TestObject
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import org.openqa.selenium.By
import org.openqa.selenium.Keys

class SupplierChecks extends ProductChecks {
  TestObject button(String n){x("//button[normalize-space(.)='"+n+"']")}
  TestObject sr(String key){x("//table[thead//th[normalize-space(.)='Tên NCC']]//tbody/tr[td[1][normalize-space(.)='"+key+"']]")}
  TestObject srows(){x("//table[thead//th[normalize-space(.)='Tên NCC']]//tbody/tr")}
  TestObject sfield(String label){x("//form//div[label[starts-with(normalize-space(.),'"+label+"')]]/input")}
  TestObject ssearch(){css("input[placeholder='Tìm theo tên hoặc mã NCC...']")}
  void supplierPage(){
    // Avoid unnecessary same-route reload; reset search through the actual UI.
    if(W.getUrl()==base+'/admin/suppliers' && W.waitForElementVisible(ssearch(),3,FH.OPTIONAL)){
      if(value(ssearch())!='')supplierSearch('')
    }else{
      W.navigateToUrl(base+'/admin/suppliers')
      if(!W.waitForElementVisible(ssearch(),15,FH.OPTIONAL)){W.comment('Retry read-only navigation; previous URL='+W.getUrl());W.navigateToUrl(base+'/admin/suppliers')}
    }
    visible(ssearch());visible(srows())
  }
  void clearInput(TestObject t){W.sendKeys(t,Keys.chord(Keys.CONTROL,'a'));W.sendKeys(t,Keys.BACK_SPACE.toString());W.verifyEqual(value(t),'')}
  void supplierSearch(String q){clearInput(ssearch());if(q)type(ssearch(),q);click(button('Tìm'));W.waitForElementNotPresent(x("//p[normalize-space(.)='Đang tải...']"),15)}
  List cells(String key){visible(sr(key));W.findWebElement(sr(key),5).findElements(By.tagName('td')).collect{it.text}}
  void verifySeedSuppliers(){
    // Seed script uses 01–03 rather than 001–003 in the plan.
    [['QA-NCC-01','Xưởng may mẫu An'],['QA-NCC-02','Xưởng may mẫu Bình'],['QA-NCC-03','Nhà cung cấp giày mẫu C']].each{v->
      def c=cells(v[0]);assert c[1]==v[1];assert c[5]=='Hoạt động'
    }
  }
  void openSupplier(String key,String name,String email='ncc@kidstyle.test'){
    click(button('Thêm nhà cung cấp'));visible(sfield('Tên nhà cung cấp'))
    if(name)type(sfield('Tên nhà cung cấp'),name)
    type(sfield('Mã NCC'),key);type(sfield('Người liên hệ'),'QA KidStyle')
    type(sfield('Email'),email)
  }
  void createSupplier(String key,String name){supplierPage();openSupplier(key,name);click(button('Thêm mới'));W.waitForElementNotPresent(sfield('Tên nhà cung cấp'),20);W.verifyElementNotPresent(sfield('Tên nhà cung cấp'),2);supplierPage();supplierSearch(key);visible(sr(key));assert W.findWebElements(sr(key),5).size()==1;assert cells(key)[1]==name}
  void editSupplier(String key){supplierPage();supplierSearch(key);click(x("//tr[td[1][normalize-space(.)='"+key+"']]/td[last()]/button[1]"));visible(sfield('Tên nhà cung cấp'));W.verifyEqual(value(sfield('Mã NCC')),key)}
  void removeSupplier(String key){supplierPage();supplierSearch(key);if(W.verifyElementPresent(sr(key),2,FH.OPTIONAL)){assert key.startsWith('QA-RUN-NCC')||key.startsWith('QA-FX-NCC');click(x("//tr[td[1][normalize-space(.)='"+key+"']]/td[last()]/button[2]"));click(x("//div[@role='dialog']//button[normalize-space(.)='Xóa']"));W.waitForElementNotPresent(sr(key),20);W.verifyElementNotPresent(sr(key),2)}}
  @Keyword
  void runSupplier(int tc){
    System.setProperty('kidstyle.qa.keepAdminBrowser','true')
    try{W.callTestCase(findTestCase('TS_01_Admin_Login/TC-01-01_DangNhapHopLe'),[:],FH.STOP_ON_FAILURE)}finally{System.clearProperty('kidstyle.qa.keepAdminBrowser')}
    String suffix=UUID.randomUUID().toString().substring(0,8).toUpperCase()
    String key='QA-FX-NCC01-'+suffix;String name='Xưởng QA '+suffix;String rename='Xưởng QA sửa '+suffix
    boolean made=false
    try{
      W.maximizeWindow();supplierPage();verifySeedSuppliers()
      if(tc==1){W.takeScreenshot();return}
      if(tc==3){
        openSupplier(key,'');click(button('Thêm mới'));visible(sfield('Tên nhà cung cấp'))
        def el=W.findWebElement(sfield('Tên nhà cung cấp'),5)
        assert el.getDomProperty('validationMessage')?.trim():'Expected required-name validation'
        W.takeScreenshot();click(button('Hủy'));supplierPage();supplierSearch(key);W.verifyElementNotPresent(sr(key),2);return
      }
      made=true;if(tc==2)createSupplier(key,name);else QaFixtures.supplier(key,name)
      switch(tc){
        case 2: assert cells(key)[4]=='ncc@kidstyle.test';assert cells(key)[5]=='Hoạt động';break
        case 4:
          supplierPage();openSupplier(key,'Tên khác '+suffix);click(button('Thêm mới'))
          visible(x("//*[contains(@class,'admin-ui-toast') and contains(normalize-space(.),'Mã nhà cung cấp đã tồn tại')]"))
          visible(sfield('Tên nhà cung cấp'));W.takeScreenshot();click(button('Hủy'))
          supplierPage();supplierSearch(key);assert W.findWebElements(sr(key),5).size()==1;assert cells(key)[1]==name;break
        case 5: case 6:
          editSupplier(key);type(sfield('Tên nhà cung cấp'),rename);type(sfield('Email'),'ncc-sua@kidstyle.test');click(button('Cập nhật'));W.waitForElementNotPresent(sfield('Tên nhà cung cấp'),20)
          supplierPage();supplierSearch(key);assert cells(key)[1]==rename;assert cells(key)[4]=='ncc-sua@kidstyle.test'
          if(tc==5){editSupplier(key);W.verifyEqual(value(sfield('Mã NCC')),key);W.verifyEqual(value(sfield('Tên nhà cung cấp')),rename);W.verifyEqual(value(sfield('Email')),'ncc-sua@kidstyle.test');click(button('Hủy'))}
          else{supplierPage();int n=W.findWebElements(srows(),5).size();supplierSearch(rename);visible(sr(key));assert W.findWebElements(srows(),5).size()==1;supplierSearch('');verifySeedSuppliers();visible(sr(key));assert W.findWebElements(srows(),5).size()==n}
          break
        case 7:
          editSupplier(key);W.uncheck(css('#ncc-active'));click(button('Cập nhật'));W.waitForElementNotPresent(sfield('Tên nhà cung cấp'),20);supplierPage();supplierSearch(key);assert cells(key)[5]=='Ngừng'
          W.navigateToUrl(base+'/admin/stock-receipts/new');def sel=x("//div[label[normalize-space(.)='Nhà cung cấp']]/select");visible(sel)
          W.waitForElementPresent(x("//div[label[normalize-space(.)='Nhà cung cấp']]/select/option[normalize-space(.)='Xưởng may mẫu An']"),20)
          W.verifyElementNotPresent(x("//div[label[normalize-space(.)='Nhà cung cấp']]/select/option[normalize-space(.)='"+name+"']"),2);break
        case 8:
          removeSupplier(key);supplierPage();verifySeedSuppliers();supplierSearch(key);W.verifyElementNotPresent(sr(key),2);made=false
          W.navigateToUrl(base+'/admin/stock-receipts');visible(css("input[placeholder='Tìm theo mã phiếu hoặc tên NCC...']"))
          type(css("input[placeholder='Tìm theo mã phiếu hoặc tên NCC...']"),'QA-NHAP-00');click(button('Lọc'));['001','002','003'].each{visible(x("//a[normalize-space(.)='QA-NHAP-"+it+"']"))};break
        default: assert false:'Unknown TS06 case'
      }
      W.takeScreenshot()
    }finally{try{if(made){if(tc==2)removeSupplier(key);else QaFixtures.removeSupplier(key)}}finally{W.closeBrowser()}}
  }
}
