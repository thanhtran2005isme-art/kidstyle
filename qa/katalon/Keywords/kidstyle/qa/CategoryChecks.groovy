package kidstyle.qa
import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as W
import com.kms.katalon.core.model.FailureHandling as FH
import com.kms.katalon.core.testobject.TestObject
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import org.openqa.selenium.By

class CategoryChecks extends ProductChecks {
  TestObject cat(String n){x("//div[contains(@class,'taxonomy-board-grid')]//span[normalize-space(.)='"+n+"' and following-sibling::div/button[normalize-space(.)='Sửa']]")}
  TestObject root(String n){x("//article[contains(@class,'taxonomy-card') and .//h3[normalize-space(.)='"+n+"']]")}
  TestObject btn(String n){x("//button[normalize-space(.)='"+n+"']")}
  TestObject field(){css(".taxonomy-form-group input")}
  TestObject parent(){x("//div[contains(@class,'taxonomy-form-group')][label[normalize-space(.)='Danh mục cha']]/select")}
  void page(){W.navigateToUrl(base+'/admin/categories');visible(css('.taxonomy-board-grid'));visible(root('Bé trai'))}
  boolean exists(String n){W.verifyElementPresent(cat(n),2,FH.OPTIONAL)}
  void create(String n){click(btn('Thêm danh mục'));visible(field());W.selectOptionByLabel(parent(),'Bé trai',false);if(n)type(field(),n);type(css('.taxonomy-form-group textarea'),'Dữ liệu QA TS04')}
  void submitCat(){click(btn('Lưu danh mục'))}
  void closeCat(){click(css('.taxonomy-modal-close'))}
  void saved(String n){W.waitForElementNotPresent(field(),20);visible(cat(n))}
  void removeCat(String n){page();if(exists(n)){click(x("//span[normalize-space(.)='"+n+"']/following-sibling::div/button[normalize-space(.)='Xóa']"));click(x("//div[@role='dialog']//button[normalize-space(.)='Xóa danh mục']"));W.waitForElementNotPresent(cat(n),20);W.verifyElementNotPresent(cat(n),2)}}
  List seedNames(){['Bé trai','Bé gái','Sơ sinh','Giày dép và phụ kiện','Áo bé trai','Quần bé trai','Áo bé gái','Váy đầm','Đồ sơ sinh','Giày thể thao']}
  void seed(){seedNames().take(4).each{visible(root(it))};seedNames().drop(4).each{visible(cat(it))}}
  @Keyword
  void runCategory(int tc){
    System.setProperty('kidstyle.qa.keepAdminBrowser','true')
    try{W.callTestCase(findTestCase('TS_01_Admin_Login/TC-01-01_DangNhapHopLe'),[:],FH.STOP_ON_FAILURE)}finally{System.clearProperty('kidstyle.qa.keepAdminBrowser')}
    String suffix=UUID.randomUUID().toString().substring(0,8)
    String n='QA Áo khoác bé '+suffix; String renamed='QA Áo ấm bé '+suffix; String key='QA-FX-TS04-'+suffix.toUpperCase();String slug=key.toLowerCase();Map fixture=null
    try{
      W.maximizeWindow();page()
      if(tc==1){seed();W.navigateToUrl(base+'/');visible(x("//div[contains(@class,'home-page')]//a[contains(@href,'/products') and normalize-space(.)='Áo bé trai']"));click(x("//div[contains(@class,'home-page')]//a[contains(@href,'/products') and normalize-space(.)='Áo bé trai']"));visible(x("//*[normalize-space(.)='Áo thun cotton bé trai']"));visible(x("//*[normalize-space(.)='Áo polo bé trai']"));return}
      if(tc==3){create('');submitCat();visible(x("//*[normalize-space(.)='Vui lòng nhập tên danh mục trước khi lưu.']"));visible(field());closeCat();page();seed();return}
      if(tc==2){create(n);submitCat();saved(n)}else QaFixtures.category(n,slug);page();visible(cat(n))
      switch(tc){
        case 2: W.verifyEqual(W.findWebElements(cat(n),5).size(),1);break
        case 4: create(n);submitCat();visible(x("//*[contains(normalize-space(.),'đã tồn tại trong danh mục cha này') and not(*)]"));visible(field());closeCat();page();W.verifyEqual(W.findWebElements(cat(n),5).size(),1);break
        case 5:
        case 6:
          click(x("//span[normalize-space(.)='"+n+"']/following-sibling::div/button[normalize-space(.)='Sửa']"));type(field(),renamed);submitCat();saved(renamed);page();visible(cat(renamed));W.verifyElementNotPresent(cat(n),2)
          if(tc==6){type(css('.taxonomy-search-field input'),'QA Áo ấm');visible(cat(renamed));W.verifyElementNotPresent(cat('Áo bé trai'),2);W.sendKeys(css('.taxonomy-search-field input'),org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL,'a'));W.sendKeys(css('.taxonomy-search-field input'),org.openqa.selenium.Keys.BACK_SPACE.toString());W.verifyEqual(value(css('.taxonomy-search-field input')),'');seed();visible(cat(renamed))}
          break
        case 7: removeCat(n);page();W.verifyElementNotPresent(cat(n),2);seed();break
        case 8:
          fixture=QaFixtures.product(key,'QA linked '+suffix,0,100000,'active',['110'],slug);edit(key);String id=editId();W.verifyEqual(W.findWebElement(o('sel_MainCategory'),5).findElement(By.cssSelector('option:checked')).text.trim(),n);page();visible(cat(n))
          click(x("//span[normalize-space(.)='"+n+"']/following-sibling::div/button[normalize-space(.)='Xóa']"));click(x("//div[@role='dialog']//button[normalize-space(.)='Xóa danh mục']"))
          // Wait for the real success/error acknowledgement, then verify persisted product.
          visible(x("//*[not(*) and (normalize-space(.)='Đã xóa danh mục.' or normalize-space(.)='Không thể xóa danh mục' or normalize-space(.)='Đã xóa danh mục')]"))
          page();visible(cat(n));edit(key);W.verifyEqual(editId(),id);W.verifyEqual(value(o('txt_Name')),'QA linked '+suffix)
          W.verifyEqual(W.findWebElement(o('sel_MainCategory'),5).findElement(By.cssSelector('option:checked')).text.trim(),n)
          break
        default: assert false:'Unknown TS04 case'
      }
    }finally{
      try{if(tc==8)QaFixtures.removeProduct(fixture);if(tc!=1 && tc!=3){removeCat(renamed);removeCat(n)}}finally{W.closeBrowser()}
    }
  }

}
