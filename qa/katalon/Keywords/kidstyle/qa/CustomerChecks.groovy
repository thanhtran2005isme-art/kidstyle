package kidstyle.qa
import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as W
import com.kms.katalon.core.model.FailureHandling as FH
import com.kms.katalon.core.testobject.TestObject
import org.openqa.selenium.By

class CustomerChecks extends OrderChecks {
  TestObject cs(){ph('Tên, email, số điện thoại, tag...')}
  TestObject card(String email){x("//article[contains(@class,'customers-roster-card') and .//span[normalize-space(.)='"+email+"']]")}
  TestObject cards(){css('.customers-roster-card')}
  void customersPage(){
    W.navigateToUrl(base+'/admin/customers');visible(cs());visible(css('.customers-roster-list'))
  }
  void findCustomer(String keyword){customersPage();type(cs(),keyword)}
  void seedCustomers(){
    (1..3).each{i->
      String email='customer'+i+'@kidstyle.test';visible(card(email));def el=W.findWebElement(card(email),5)
      assert el.findElement(By.tagName('h3')).text=='Khách QA '+i
      assert el.text.contains(String.format('%010d',i))
    }
    assert W.findWebElements(cards(),5).size()>=3
    assert !W.getText(css('.customers-admin-page')).toLowerCase().contains('matkhauhash')
    assert !W.getText(css('.customers-admin-page')).contains('$2a$')
    assert !W.getText(css('.customers-admin-page')).contains('$2b$')
    W.verifyElementNotPresent(css('.customers-admin-page input[type=password]'),1)
  }
  void openProfile(String email){
    findCustomer(email);visible(card(email));click(x("//article[contains(@class,'customers-roster-card') and .//span[normalize-space(.)='"+email+"']]//button[normalize-space(.)='Mở hồ sơ']"))
    visible(css('.customers-dossier-hero'));assert W.getText(css('.customers-dossier-hero')).contains(email)
  }
  String accountState(String email){visible(card(email));W.findWebElement(card(email),5).findElement(By.cssSelector('.customer-account-status')).text}
  void toggleAccount(String email,boolean enable){
    findCustomer(email);visible(card(email));String previous=enable?'Ngừng hoạt động':'Hoạt động';W.verifyEqual(accountState(email),previous)
    String label=enable?'Mở khóa':'Khóa';click(x("//article[contains(@class,'customers-roster-card') and .//span[normalize-space(.)='"+email+"']]//button[normalize-space(.)='"+label+"']"))
    click(x("//div[@role='dialog']//button[normalize-space(.)='"+label+" tài khoản']"))
    visible(x("//article[contains(@class,'customers-roster-card') and .//span[normalize-space(.)='"+email+"']]//*[contains(@class,'customer-account-status') and normalize-space(.)='"+(enable?'Hoạt động':'Ngừng hoạt động')+"']"))
    findCustomer(email);W.verifyEqual(accountState(email),enable?'Hoạt động':'Ngừng hoạt động')
  }
  @Keyword
  void runCustomer(int tc){
    adminLogin()
    Map p=null;Map a=null
    try{
      if(tc<=5){customersPage();seedCustomers()}
      switch(tc){
        case 1: break
        case 2:
          findCustomer('Khách QA 1');visible(card('customer1@kidstyle.test'));assert W.findWebElements(cards(),5).every{it.findElement(By.tagName('h3')).text.contains('Khách QA 1')};break
        case 3:
          findCustomer('customer2@kidstyle.test');visible(card('customer2@kidstyle.test'));assert W.findWebElements(cards(),5).size()==1;break
        case 4:
          findCustomer('qa-missing@kidstyle.test');visible(css('.customers-roster-empty'));W.verifyElementNotPresent(cards(),2)
          clearSearch(cs());seedCustomers();break
        case 5:
          openProfile('customer1@kidstyle.test');def hero=W.getText(css('.customers-dossier-hero'));assert hero.contains('Khách QA 1')&&hero.contains('0000000001')&&hero.contains('customer1@kidstyle.test');assert !hero.contains('$2a$');W.verifyElementNotPresent(css('.customers-dossier input[type=password]'),1);break
        case 6:
          p=prepareProduct();a=QaFixtures.account(newAccount())
          Map order=QaFixtures.order(a,p,1,'completed');openProfile(a.email)
          def list=css('.customer-order-list .customer-order-item');visible(list);def items=W.findWebElements(list,5)
          assert items.size()==1;assert items[0].text.contains(order.code)&&items[0].text.contains('Hoàn tất')
          W.verifyEqual(num(x("//div[contains(@class,'customers-dossier-metrics')]/article[span[normalize-space(.)='Tổng chi tiêu']]/strong")),order.total)
          W.verifyEqual(num(x("//div[contains(@class,'customers-dossier-metrics')]/article[span[normalize-space(.)='Đơn hàng']]/strong")),1L)
          break
        case 7: case 8:
          a=QaFixtures.account(newAccount());findCustomer(a.email);W.verifyEqual(accountState(a.email),'Hoạt động');toggleAccount(a.email,false)
          if(tc==8)toggleAccount(a.email,true)
          W.takeScreenshot()
          W.closeBrowser();W.openBrowser('');W.maximizeWindow();loginQA(a,tc==7);break
        default: assert false:'Unknown TS09 case'
      }
      W.takeScreenshot()
    }finally{
      try{QaFixtures.hide(p)}finally{W.closeBrowser()}
    }
  }
}
