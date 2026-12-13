package kidstyle.qa
import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as W
import com.kms.katalon.core.model.FailureHandling as FH
import com.kms.katalon.core.testobject.TestObject
import org.openqa.selenium.By
import org.openqa.selenium.Keys
import java.time.LocalDate

class CouponChecks extends MarketingChecks {
  String beginDate(){LocalDate.now().minusDays(1).toString()}
  String endDate(){LocalDate.now().plusDays(30).toString()}
  TestObject cs(){ph('Tim theo ma coupon hoặc mô tả...')}
  TestObject cr(String key){x("//tr[.//div[contains(@class,'marketing-code-cell')]/strong[normalize-space(.)='"+key+"']]")}
  TestObject cf(String label,String tag='input'){x("//div[contains(@class,'marketing-modal')]//div[contains(@class,'form-group')][label[normalize-space(.)='"+label+"']]/"+tag)}
  TestObject action(String key,String title){x("//tr[.//div[contains(@class,'marketing-code-cell')]/strong[normalize-space(.)='"+key+"']]//button[@title='"+title+"']")}
  void couponPage(){
    if(W.getUrl()!=base+'/admin/coupons' || !W.waitForElementVisible(cs(),4,FH.OPTIONAL))go('/admin/coupons',cs())
    if(value(cs())!='')clearSearch(cs())
    visible(cr('QA10'))
  }
  void findCoupon(String key){
    if(W.getUrl()!=base+'/admin/coupons' || !W.waitForElementVisible(cs(),4,FH.OPTIONAL))couponPage()
    if(value(cs())!=key){
      if(value(cs())!='')clearSearch(cs())
      W.sendKeys(cs(),key);W.verifyEqual(value(cs()),key)
    }
  }
  String cell(String key,String selector){visible(cr(key));W.findWebElement(cr(key),5).findElement(By.cssSelector(selector)).text}
  Map seedCoupon(){
    findCoupon('QA10');visible(cr('QA10'))
    assert W.findWebElements(cr('QA10'),5).size()==1
    def valueText=cell('QA10','.marketing-value-cell')
    assert valueText.contains('10%') && valueText.contains('100.000') && valueText.contains('50.000')
    String used=cell('QA10','.marketing-progress-cell strong');assert used==~ /\d+\/100/
    assert W.findWebElement(cr('QA10'),5).findElement(By.cssSelector('.marketing-status-pill')).getAttribute('class').split(' ').contains('active')
    [value:valueText,used:used,dates:cell('QA10','.marketing-date-stack'),desc:cell('QA10','.marketing-code-cell')]
  }
  void rawNumber(TestObject t,String raw){
    visible(t);W.sendKeys(t,Keys.chord(Keys.CONTROL,'a'));W.sendKeys(t,raw);W.verifyEqual(value(t),raw)
  }
  void dateInput(String label,String iso){
    def t=cf(label);visible(t)
    // Native date input has browser locale-dependent segments; dispatch input/change from the actual DOM control.
    W.executeJavaScript("const e=arguments[0]; Object.getOwnPropertyDescriptor(HTMLInputElement.prototype,'value').set.call(e,arguments[1]); e.dispatchEvent(new Event('input',{bubbles:true})); e.dispatchEvent(new Event('change',{bubbles:true}));",[W.findWebElement(t,5),iso])
    W.verifyEqual(value(t),iso)
  }
  void fillCoupon(String key,String kind,String val,int min=100000,int limit=100,String start=beginDate(),String end=endDate()){
    if(key)type(cf('Ma coupon'),key)
    W.selectOptionByValue(cf('Loai giảm giá','select'),kind,false)
    rawNumber(cf('Giá trị'),val);rawNumber(cf('Don tối thiểu'),min.toString());rawNumber(cf('Tong luot sử dụng'),limit.toString())
    dateInput('Bắt đầu',start);dateInput('Ket thuc',end)
    type(cf('Mô tả'),'QA tự động '+(key?:'EMPTY'))
  }
  void checkDialogLayout(){
    visible(css('.admin-page-dialog-overlay .marketing-modal'))
    def driver=com.kms.katalon.core.webui.driver.DriverFactory.getWebDriver()
    def original=driver.manage().window().getSize()
    try{
      [new org.openqa.selenium.Dimension(1024,900), new org.openqa.selenium.Dimension(480,850)].each{size->
        driver.manage().window().setSize(size)
        W.delay(1)
        def geometry=W.executeJavaScript("""const o=document.querySelector('.admin-page-dialog-overlay'),d=o.querySelector('.modal-dialog'),b=d.querySelector('.modal-body'),f=d.querySelector('.modal-footer'),r=d.getBoundingClientRect(),z=f.getBoundingClientRect(),button=f.querySelector('.btn-primary'),p=button.getBoundingClientRect();return {inside:r.left>=0&&r.top>=0&&r.right<=innerWidth+1&&r.bottom<=innerHeight+1,centered:Math.abs((r.left+r.right)/2-innerWidth/2)<3,footer:z.bottom<=innerHeight+1,hit:button.contains(document.elementFromPoint(p.x+p.width/2,p.y+p.height/2)),scroll:getComputedStyle(b).overflowY,host:o.parentElement.classList.contains('admin-wrapper'),overlay:Math.abs(o.getBoundingClientRect().width-innerWidth)<2};""",[])
        W.comment('Dialog viewport '+size+' geometry='+geometry)
        assert geometry.inside && geometry.centered && geometry.footer && geometry.hit && geometry.host && geometry.overlay
        assert geometry.scroll in ['auto','scroll']
        W.takeScreenshot()
      }
    }finally{driver.manage().window().setSize(original);W.maximizeWindow()}
  }
  void addCoupon(String key,String kind,String val,int min=100000,int limit=100){
    couponPage();click(b('Thêm ma'));visible(cf('Ma coupon'));if(key.startsWith('QA-RUN-PCT'))checkDialogLayout();fillCoupon(key,kind,val,min,limit)
    click(b('Lưu coupon'));W.waitForElementNotPresent(css('.marketing-modal'),60);W.verifyElementNotPresent(css('.marketing-modal'),2)
    findCoupon(key);visible(cr(key));assert W.findWebElements(cr(key),5).size()==1
  }
  void seedForCoupon(String key,String kind,int val,int min=100000,int limit=100){
    QaFixtures.coupon(key,kind,val,min,limit)
    go('/admin/coupons',cs());findCoupon(key);visible(cr(key))
  }
  void openEdit(String key){findCoupon(key);click(action(key,'Chỉnh sửa'));visible(cf('Ma coupon'))}
  void verifyForm(String key,String kind,String val,int min,int limit){
    go('/admin/coupons',cs());openEdit(key);W.verifyEqual(value(cf('Ma coupon')),key);W.verifyEqual(value(cf('Loai giảm giá','select')),kind)
    W.verifyEqual(value(cf('Giá trị')),val);W.verifyEqual(value(cf('Don tối thiểu')),min.toString());W.verifyEqual(value(cf('Tong luot sử dụng')),limit.toString())
    W.verifyEqual(value(cf('Bắt đầu')),beginDate());W.verifyEqual(value(cf('Ket thuc')),endDate());click(css('.marketing-modal .modal-close'))
  }
  void deleteCoupon(String key){
    assert key.startsWith('QA-RUN-')
    findCoupon(key);if(W.verifyElementPresent(cr(key),2,FH.OPTIONAL)){
      click(action(key,'Xóa'));click(x("//div[@role='dialog']//button[normalize-space(.)='Xóa coupon']"));W.waitForElementNotPresent(cr(key),20)
      go('/admin/coupons',cs());findCoupon(key);W.verifyElementNotPresent(cr(key),2)
    }
  }
  void checkoutReady(Map a,String id,String product,int qty=1){
    W.navigateToUrl(base+'/product/'+id);visible(css('.pd-name'));W.verifyEqual(W.getText(css('.pd-name')),product)
    click(x("//button[contains(@class,'pd-color-swatch') and normalize-space(.)='Trắng']"))
    click(x("//button[contains(@class,'pd-size-btn') and normalize-space(.)='110']"))
    for(int i=1;i<qty;i++)click(x("//div[contains(@class,'pd-qty')]//button[normalize-space(.)='+']"))
    W.verifyEqual(value(css('.pd-qty input')),qty.toString())
    click(css('.pd-secondary-actions .pd-add-cart'));visible(css('.ivy-btn-order'));click(css('.ivy-btn-order'))
    visible(ph('Họ tên'));type(ph('Họ tên'),a.name);type(ph('Số điện thoại'),a.phone)
    selectFirst(x("//select[option[normalize-space(.)='Tỉnh/Thành phố']]"),"//select[option[normalize-space(.)='Tỉnh/Thành phố']]/option[@value!='']")
    selectFirst(x("//select[option[normalize-space(.)='Quận/Huyện']]"),"//select[option[normalize-space(.)='Quận/Huyện']]/option[@value!='']")
    selectFirst(x("//select[option[normalize-space(.)='Phường/xã']]"),"//select[option[normalize-space(.)='Phường/xã']]/option[@value!='']")
    type(ph('Số nhà, tên đường'),'QA nội bộ '+a.name)
    visible(x("//label[.//input[@name='shipping'] and contains(normalize-space(.),'Giao hàng nội bộ')]"))
    click(x("//label[.//input[@name='shipping'] and contains(normalize-space(.),'Giao hàng nội bộ')]"))
    click(x("//label[.//input[@name='payment'] and contains(normalize-space(.),'COD')]"))
  }
  Map submitWithCoupon(Map a,Map p,String key){
    checkoutReady(a,p.id,p.name)
    type(ph('Mã giảm giá'),key);click(b('ÁP DỤNG'));visible(css('.ivy-promo-applied'));assert W.getText(css('.ivy-promo-applied')).contains(key)
    long subtotal=summary('Tạm tính');long ship=summary('Phí vận chuyển');long total=summary('Tiền thanh toán')
    assert subtotal==129000L;assert total==subtotal+ship-20000L
    click(b('XEM LẠI ĐƠN'));visible(b('Xác nhận đặt hàng'));click(b('Xác nhận đặt hàng'));visible(x("//h1[normalize-space(.)='Đặt hàng thành công!']"))
    String code=W.getText(x("//div[contains(@class,'ivy-info-row') and span[normalize-space(.)='Mã đơn hàng']]/strong"))
    W.verifyEqual(num(x("//div[contains(@class,'ivy-info-row') and span[normalize-space(.)='Tổng tiền']]/strong")),total)
    [code:code,total:total]
  }
  void rejectCheckoutCoupon(Map a,Map p,String key,String msg){
    checkoutReady(a,p.id,p.name)
    long before=summary('Tiền thanh toán');type(ph('Mã giảm giá'),key);click(b('ÁP DỤNG'))
    visible(x("//*[not(*) and contains(normalize-space(.),'"+msg+"')]"))
    W.verifyElementNotPresent(css('.ivy-promo-applied'),2);W.verifyEqual(summary('Tiền thanh toán'),before);W.takeScreenshot()
    // Release reservation through normal cart UI, not direct DB editing.
    W.navigateToUrl(base+'/cart')
    def remove=x("//button[contains(@class,'ivy-remove') or @title='Xóa' or @aria-label='Xóa']")
    if(W.verifyElementPresent(remove,2,FH.OPTIONAL))click(remove)
  }
  @Keyword
  void runCoupon(int tc){
    adminLogin()
    String key='QA-RUN-'+(tc==3||tc==12?'FIX':tc==10?'LIMIT':tc in [6,7,8]?'BAD':'PCT')+'-'+nonce()
    Map baseline=null;Map p=null;Map a=null;Map order=null;boolean attempted=false
    try{
      baseline=seedCoupon()
      switch(tc){
        case 1: break
        case 2: attempted=true;addCoupon(key,'percent','15');verifyForm(key,'percent','15',100000,100);assert cell(key,'.marketing-value-cell').contains('15%');break
        case 3: attempted=true;addCoupon(key,'fixed','20000');verifyForm(key,'fixed','20000',100000,100);assert cell(key,'.marketing-value-cell').contains('20.000');break
        case 4: case 5: case 6: case 7: case 8:
          couponPage();click(b('Thêm ma'));visible(cf('Ma coupon'))
          attempted=(tc in [6,7,8]);fillCoupon(tc==4?'':tc==5?'QA10':key,tc==7?'fixed':'percent',tc==6?'101':tc==7?'-10000':'15',100000,100,beginDate(),tc==8?LocalDate.now().minusDays(2).toString():endDate())
          click(b('Lưu coupon'));visible(css('.marketing-modal .alert-danger'))
          String err=W.getText(css('.marketing-modal .alert-danger'))
          assert err.contains(tc==4?'Cần nhập':tc==5?'đã tồn tại':tc==8?'Ngày hết hạn':'Giá trị giảm giá không hợp lệ')
          W.takeScreenshot();click(css('.marketing-modal .modal-close'));W.waitForElementNotPresent(css('.marketing-modal'),60);findCoupon(key);W.verifyElementNotPresent(cr(key),2);break
        case 9:
          attempted=true;seedForCoupon(key,'percent',15);openEdit(key);rawNumber(cf('Giá trị'),'20');rawNumber(cf('Don tối thiểu'),'200000');click(b('Lưu coupon'));W.waitForElementNotPresent(css('.marketing-modal'),60)
          verifyForm(key,'percent','20',200000,100);assert cell(key,'.marketing-value-cell').contains('20%');break
        case 10:
          attempted=true;seedForCoupon(key,'fixed',20000,100000,1);p=prepareProduct();a=QaFixtures.account(newAccount());loginQA(a)
          order=submitWithCoupon(a,p,key);findCoupon(key);W.verifyEqual(cell(key,'.marketing-progress-cell strong'),'1/1');assert W.findWebElement(cr(key),5).findElement(By.cssSelector('.marketing-status-pill')).getAttribute('class').contains('exhausted')
          rejectCheckoutCoupon(a,p,key,'Mã giảm giá đã hết lượt sử dụng');findCoupon(key);W.verifyEqual(cell(key,'.marketing-progress-cell strong'),'1/1');break
        case 11:
          attempted=true;seedForCoupon(key,'percent',15);findCoupon(key);click(action(key,'Tạm dừng / tiếp tục'));visible(x("//tr[.//strong[normalize-space(.)='"+key+"']]//span[contains(@class,'marketing-status-pill') and contains(@class,'paused')]"))
          findCoupon(key);assert cell(key,'.marketing-status-pill').equalsIgnoreCase('Tạm dừng')
          p=prepareProduct();a=QaFixtures.account(newAccount());loginQA(a);rejectCheckoutCoupon(a,p,key,'Mã giảm giá không tồn tại');break
        case 12:
          attempted=true;seedForCoupon(key,'fixed',20000);ordersPage();def before=W.getText(css('.orders-overview-card:first-child strong'));deleteCoupon(key);attempted=false
          ordersPage();W.verifyEqual(W.getText(css('.orders-overview-card:first-child strong')),before);break
        default: assert false:'Unknown TS10 case'
      }
      W.takeScreenshot();W.verifyEqual(seedCoupon(),baseline)
    }finally{
      try{
        if(order){advance(order.code,'cancelled');findCoupon(key);W.verifyEqual(cell(key,'.marketing-progress-cell strong'),'0/1');click(action(key,'Tạm dừng / tiếp tục'))}
        else if(attempted)deleteCoupon(key)
        QaFixtures.hide(p)
      }finally{W.closeBrowser()}
    }
  }
}
