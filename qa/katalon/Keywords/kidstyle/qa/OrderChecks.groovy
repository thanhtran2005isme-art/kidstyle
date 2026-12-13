package kidstyle.qa
import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as W
import com.kms.katalon.core.model.FailureHandling as FH
import com.kms.katalon.core.testobject.TestObject
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import org.openqa.selenium.By
import org.openqa.selenium.Keys

class OrderChecks extends InventoryChecks {
  void adminLogin(){
    System.setProperty('kidstyle.qa.keepAdminBrowser','true')
    try{W.callTestCase(findTestCase('TS_01_Admin_Login/TC-01-01_DangNhapHopLe'),[:],FH.STOP_ON_FAILURE)}finally{System.clearProperty('kidstyle.qa.keepAdminBrowser')}
    W.maximizeWindow()
  }
  String nonce(){UUID.randomUUID().toString().substring(0,8).toUpperCase()}
  Map newAccount(){String s=nonce();[name:'Khách QA '+s,email:'qa-order-'+s.toLowerCase()+'@kidstyle.test',phone:'09'+String.format('%08d',new Random().nextInt(100000000)),password:'QA-Test!'+s]}
  TestObject ph(String p){css("input[placeholder='"+p+"']")}
  void registerQA(Map a){
    W.navigateToUrl(base+'/login?tab=register');visible(ph('Nguyễn Văn A'))
    type(ph('Nguyễn Văn A'),a.name);type(ph('email@example.com'),a.email);type(ph('09xxxxxxxx'),a.phone)
    type(ph('Tối thiểu 8 ký tự'),a.password);type(ph('Nhập lại mật khẩu'),a.password)
    W.check(css('.auth-form form input[type=checkbox]'));assert W.findWebElement(css('.auth-form form input[type=checkbox]'),5).isSelected();click(b('Tạo tài khoản'));visible(ph('email@example.com hoặc 09xxxxxxxx'))
  }
  void loginQA(Map a,boolean blocked=false){
    W.navigateToUrl(base+'/login');visible(ph('email@example.com hoặc 09xxxxxxxx'))
    type(ph('email@example.com hoặc 09xxxxxxxx'),a.email);type(ph('Nhập mật khẩu'),a.password)
    click(x("//form//button[@type='submit' and normalize-space(.)='Đăng nhập']"))
    if(blocked){
      visible(x("//*[not(*) and contains(normalize-space(.),'Tài khoản đã bị vô hiệu hóa')]"))
      W.verifyMatch(W.getUrl(),'.*/login(?:[?#].*)?$',true)
      W.navigateToUrl(base+'/orders');visible(ph('email@example.com hoặc 09xxxxxxxx'));W.verifyEqual(W.getUrl(),base+'/login');W.verifyElementNotPresent(css('.order-tracking-page'),2);W.verifyElementNotPresent(css('.user-details'),2)
    }else{
      W.waitForElementNotPresent(ph('Nhập mật khẩu'),20);W.verifyElementNotPresent(ph('Nhập mật khẩu'),2)
      W.navigateToUrl(base+'/orders');visible(css('.user-details'));assert W.getText(css('.user-details')).contains(a.name)
    }
  }
  void clearSearch(TestObject t){W.sendKeys(t,Keys.chord(Keys.CONTROL,'a'));W.sendKeys(t,Keys.BACK_SPACE.toString());W.verifyEqual(value(t),'')}
  TestObject os(){css('.orders-search-shell input')}
  TestObject orow(String code){x("//table[contains(@class,'orders-table')]//tr[.//span[contains(@class,'order-id') and normalize-space(.)='#"+code+"']]")}
  TestObject orows(){css('.orders-table tbody tr')}
  void ordersPage(){
    W.navigateToUrl(base+'/admin/orders');visible(os());W.waitForElementNotPresent(x("//h3[normalize-space(.)='Đang tải đơn hàng']"),25)
    visible(css('.orders-table-toolbar h2'))
  }
  void orderSearch(String code){ordersPage();if(code)type(os(),code)}
  String orderState(String code){
    visible(orow(code));W.findWebElement(orow(code),5).findElement(By.cssSelector('.status-select')).getAttribute('value')
  }
  void expectStatus(String code,String status){visible(orow(code));W.verifyEqual(orderState(code),status)}
  void openOrder(String code){orderSearch(code);visible(orow(code));click(x("//tr[.//span[contains(@class,'order-id') and normalize-space(.)='#"+code+"']]//button[contains(@class,'btn-action view')]"));visible(css('.orders-modal'))}
  void change(String code,String next){
    openOrder(code)
    def select=css('.orders-modal .status-select')
    W.selectOptionByValue(select,next,false)
    W.waitForElementPresent(x("//div[contains(@class,'orders-modal')]//select/option[@value='"+next+"']"),20)
    W.waitForElementNotPresent(x("//h3[normalize-space(.)='Đang tải đơn hàng']"),25)
    orderSearch(code);expectStatus(code,next)
  }
  void advance(String code,String target){
    orderSearch(code);String current=orderState(code)
    if(current=='pending' && target in ['confirmed','shipping','completed']){change(code,'confirmed');current='confirmed'}
    if(current=='confirmed' && target in ['shipping','completed']){change(code,'shipping');current='shipping'}
    if(current=='shipping' && target=='completed'){change(code,'completed');current='completed'}
    if(target=='cancelled' && current in ['pending','confirmed']){change(code,'cancelled');current='cancelled'}
    assert current==target
  }
  void checkCustomerOrder(String code,String state){
    W.navigateToUrl(base+'/orders')
    def obj=x("//div[contains(@class,'order-card') and .//span[contains(@class,'order-id') and normalize-space(.)='#"+code+"']]")
    visible(obj);def el=W.findWebElement(obj,5).findElement(By.cssSelector('.order-status'));assert el.getAttribute('class').split(' ').contains(state)
  }
  void selectFirst(TestObject t,String xpathOptions){
    W.waitForElementPresent(x(xpathOptions),25);visible(t);W.selectOptionByIndex(t,1)
  }
  long money(String text){def s=text.replaceAll('[^0-9]','');s?Long.parseLong(s):0L}
  long summary(String label){num(x("//div[contains(@class,'ivy-summary-row') and span[1][normalize-space(.)='"+label+"']]/span[last()]"))}
  Map checkout(Map a,String id,String product,int qty=1,boolean coupon=false){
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
    if(coupon){type(ph('Mã giảm giá'),'QA10');click(b('ÁP DỤNG'));visible(css('.ivy-promo-applied'));assert W.getText(css('.ivy-promo-applied')).contains('QA10')}
    long subtotal=summary('Tạm tính');long ship=money(W.getText(x("//div[contains(@class,'ivy-summary-row') and span[1][normalize-space(.)='Phí vận chuyển']]/span[last()]")));long total=summary('Tiền thanh toán')
    assert subtotal==129000L*qty;assert total==subtotal+ship-(coupon?subtotal/10:0)
    click(b('XEM LẠI ĐƠN'));visible(b('Xác nhận đặt hàng'));click(b('Xác nhận đặt hàng'))
    visible(x("//h1[normalize-space(.)='Đặt hàng thành công!']"))
    String code=W.getText(x("//div[contains(@class,'ivy-info-row') and span[normalize-space(.)='Mã đơn hàng']]/strong"))
    assert code?.trim();W.verifyEqual(num(x("//div[contains(@class,'ivy-info-row') and span[normalize-space(.)='Tổng tiền']]/strong")),total)
    W.comment('QA COD '+code+' total='+total);W.takeScreenshot()
    return [code:code,total:total,subtotal:subtotal,ship:ship,discount:subtotal+ship-total,qty:qty,product:product]
  }
  long couponUsed(){
    W.navigateToUrl(base+'/admin/coupons');def row=x("//tr[.//strong[normalize-space(.)='QA10']]");visible(row)
    def el=W.findWebElement(row,5).findElements(By.tagName('strong')).find{it.text==~ /\d+\/\d+/}
    assert el!=null;Long.parseLong(el.text.split('/')[0])
  }
  long reportRevenue(){
    W.navigateToUrl(base+'/admin/reports');visible(css('.reports-period-select'));W.selectOptionByValue(css('.reports-period-select'),'week',false)
    def t=x("//article[contains(@class,'reports-kpi-card') and .//span[normalize-space(.)='Doanh thu']]//strong");visible(t);W.delay(2);money(W.getText(t))
  }
  Map prepareProduct(boolean seed=false){
    if(seed){String id=QaFixtures.sql("SELECT Id FROM SanPham WHERE MaSanPham='QA-KS-001';");assert id==~ /[1-9][0-9]*/;return [key:'QA-KS-001',name:'Áo thun cotton bé trai',id:id]}
    String key='QA-FX-ORDER-'+nonce();String name='Áo QA COD '+key
    return QaFixtures.product(key,name,12)
  }
  void checkStockExact(String key,int expected,int variant){
    inv();filter(key);W.verifyEqual(stock(key),expected);W.verifyEqual(pair(vrows(key)),variant)
  }
  void verifyDetail(Map a,Map order){
    openOrder(order.code)
    def detail={String label->W.getText(x("//div[contains(@class,'orders-modal')]//div[contains(@class,'detail-row') and span[normalize-space(.)='"+label+"']]/span[last()]"))}
    assert detail('Tên khách')==a.name;assert detail('Email')==a.email;assert detail('Số điện thoại')==a.phone;assert detail('Địa chỉ').contains('QA nội bộ')
    assert W.getText(css('.orders-modal .item-name'))==order.product
    def variant=W.getText(css('.orders-modal .item-variant'));assert variant.contains('Trắng')&&variant.contains('110')&&variant.contains('SL '+order.qty)
    assert money(detail('Tạm tính'))==order.subtotal;assert money(detail('Phí ship'))==order.ship
    if(order.discount>0)assert money(detail('Giảm giá'))==order.discount
    else W.verifyElementNotPresent(x("//div[contains(@class,'orders-modal')]//span[normalize-space(.)='Giảm giá']"),2)
    W.verifyEqual(num(css('.orders-modal .grand-total-value')),order.total);W.takeScreenshot()
  }
  void checkFilter(String state,List allowed,List codes){
    ordersPage();click(css('.orders-overview-card.'+state));codes.each{visible(orow(it))}
    def rows=W.findWebElements(orows(),5);assert rows.size()>0;assert rows.every{allowed.contains(it.findElement(By.cssSelector('.status-select')).getAttribute('value'))}
  }
  void terminalState(String code,String state){
    openOrder(code)
    def opts=W.findWebElement(css('.orders-modal .status-select'),5).findElements(By.tagName('option'))
    assert opts.collect{it.getAttribute('value')}==[state]
    W.verifyElementNotPresent(css('.orders-modal .orders-status-action'),2)
    W.takeScreenshot()
  }
  @Keyword
  void runOrder(int tc){
    adminLogin()
    Map p=null;Map a=null;List orders=[]
    try{
      p=prepareProduct(tc==8);int before=12;int pv=12
      long couponBefore=tc==14?couponUsed():0
      a=QaFixtures.account(newAccount())
      int qty=tc in [8,14]?2:1
      String initial=tc in [6,10,13]?'confirmed':tc==11?'shipping':tc in [7,16]?'completed':tc==15?'pending':'pending'
      Map first
      if(tc==8){loginQA(a);first=checkout(a,p.id,p.name,qty,false)}
      else first=QaFixtures.order(a,p,qty,initial,tc==14?'QA10':null)
      orders.add(first)
      String code=first.code;orderSearch(code);expectStatus(code,initial)
      if(tc==1){def el=W.findWebElement(orow(code),5);assert el.text.contains(a.name)&&el.text.contains(a.email)&&el.text.contains('COD');W.verifyEqual(money(el.findElement(By.cssSelector('.order-price')).text),first.total)}
      if(tc==2){assert W.findWebElements(orows(),5).size()==1;assert W.getText(orow(code)).contains(code)}
      if(tc==3){orderSearch(a.email);visible(orow(code));assert W.findWebElements(orows(),5).every{it.text.contains(a.email)};orderSearch(a.name);visible(orow(code));assert W.findWebElements(orows(),5).every{it.text.contains(a.name)}}
      if(tc==4){orderSearch('QA-NOT-ORDER');visible(x("//h3[normalize-space(.)='Không có đơn hàng nào khớp']"));click(css('.orders-inline-clear'));visible(orow(code))}
      if(tc==5||tc==6||tc==7){
        Map second=QaFixtures.order(a,p,1,tc==5?'completed':tc==6?'shipping':'cancelled');orders.add(second)
        if(tc==5){checkFilter('pending',['pending'],[code]);W.verifyElementNotPresent(orow(second.code),2)}
        if(tc==6){checkFilter('shipping',['confirmed','shipping'],[code,second.code])}
        if(tc==7){checkFilter('completed',['completed'],[code]);W.verifyElementNotPresent(orow(second.code),2)}
      }
      if(tc==8)verifyDetail(a,first)
      if(tc==9){advance(code,'confirmed');loginQA(a);checkCustomerOrder(code,'confirmed')}
      if(tc==10){advance(code,'shipping');loginQA(a);checkCustomerOrder(code,'shipping')}
      if(tc==11){long rev=reportRevenue();advance(code,'completed');W.verifyEqual(reportRevenue(),rev+first.total);W.verifyEqual(reportRevenue(),rev+first.total)}
      if(tc in [12,13,14,15]){
        checkStockExact(p.key,before-qty,pv-qty)
        if(tc==14)W.verifyEqual(couponUsed(),couponBefore+1)
        advance(code,'cancelled');checkStockExact(p.key,before,pv);loginQA(a);checkCustomerOrder(code,'cancelled')
        if(tc==14)W.verifyEqual(couponUsed(),couponBefore)
        if(tc==15){terminalState(code,'cancelled');checkStockExact(p.key,before,pv)}
        orderSearch(code);assert W.findWebElements(orows(),5).size()==1
      }
      if(tc==16){terminalState(code,'completed');loginQA(a);checkCustomerOrder(code,'completed');checkStockExact(p.key,before-qty,pv-qty)}
      W.takeScreenshot()
    }finally{
      try{
        // Cancel only QA orders created here that are still cancellable; preserve terminal records.
        orders.each{o->orderSearch(o.code);if(W.verifyElementPresent(orow(o.code),2,FH.OPTIONAL)&&orderState(o.code) in ['pending','confirmed'])advance(o.code,'cancelled')}
        if(p && p.key.startsWith('QA-FX-'))QaFixtures.hide(p)
      }finally{W.closeBrowser()}
    }
  }
}
