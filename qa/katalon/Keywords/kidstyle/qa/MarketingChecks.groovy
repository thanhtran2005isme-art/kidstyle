package kidstyle.qa
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as W
import com.kms.katalon.core.model.FailureHandling as FH
import com.kms.katalon.core.testobject.TestObject
import org.openqa.selenium.By

class MarketingChecks extends OrderChecks {
  @Override void visible(TestObject t){
    assert W.waitForElementVisible(t,60,FH.OPTIONAL):'Element did not become visible: '+t.getObjectId()+' at '+W.getUrl()
    W.verifyElementVisible(t)
  }
  @Override void click(TestObject t){
    assert W.waitForElementClickable(t,60,FH.OPTIONAL):'Element did not become clickable: '+t.getObjectId()+' at '+W.getUrl()
    W.click(t)
  }
  void go(String path,TestObject ready){
    W.navigateToUrl(base+path)
    if(!W.waitForElementVisible(ready,45,FH.OPTIONAL)){
      W.comment('Retry read-only navigation: '+path+'; current='+W.getUrl())
      W.navigateToUrl(base+path)
    }
    visible(ready)
  }
  @Override void inv(){go('/admin/inventory',isearch());visible(css('.inventory-ops-table tbody tr'))}
  @Override void ordersPage(){go('/admin/orders',os());W.waitForElementNotPresent(x("//h3[normalize-space(.)='Đang tải đơn hàng']"),60);visible(css('.orders-table-toolbar h2'))}
  @Override void change(String code,String next){
    openOrder(code)
    def select=css('.orders-modal .status-select')
    W.selectOptionByValue(select,next,false)
    // Wait for the server-updated table value, not the optimistic select value.
    boolean persisted=false
    for(int i=0;i<4;i++){
      W.delay(2)
      orderSearch(code);visible(orow(code))
      if(orderState(code)==next){persisted=true;break}
    }
    assert persisted:'Order '+code+' did not persist '+next
  }
}
