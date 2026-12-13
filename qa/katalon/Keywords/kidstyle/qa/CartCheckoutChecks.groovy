package kidstyle.qa
import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as W
import com.kms.katalon.core.model.FailureHandling as FH
import com.kms.katalon.core.testobject.TestObject
import org.openqa.selenium.By

class CartCheckoutChecks extends DetailChecks {
  final String white='Trắng'
  long p1(){seedId('QA-KS-001')}
  long p2(){seedId('QA-KS-002')}
  long p12(){seedId('QA-KS-012')}
  Map item(long id,String s,String c,int n){[id:id,size:s,color:c,qty:n,price:Long.parseLong(sql("SELECT Gia FROM SanPham WHERE Id="+id+";"))]}
  long scalar(String query){Long.parseLong(sql(query))}
  long hold(long id,String s,String c){scalar("SELECT SoLuongDaGiu FROM TonKhoBienThe WHERE SanPhamId="+id+" AND KichCo="+q(s)+" AND MauSac="+q(c)+";")}
  long actualStock(long id,String s,String c){scalar("SELECT SoLuong FROM TonKhoBienThe WHERE SanPhamId="+id+" AND KichCo="+q(s)+" AND MauSac="+q(c)+";")}
  long orderCount(Map a){scalar("SELECT COUNT(*) FROM DonHang WHERE NguoiDungId="+a.id+";")}
  long used(String code='QA10'){scalar("SELECT DaSuDung FROM MaGiamGia WHERE MaCoupon="+q(code)+";")}
  void openSession(Map a){W.openBrowser('');W.maximizeWindow();loginQA(a)}
  void addCart(Map v){
    detail(v.id as long);chooseColor(v.color)
    long stock=available(v.id as long,v.size,v.color);assert stock>=v.qty
    chooseSize(v.size,stock)
    // For bulk setup use the actual quantity field; plus-button behavior is covered in TS19/20.
    if(v.qty>2){
      W.scrollToElement(qty(),10)
      W.sendKeys(qty(),org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL,'a'))
      W.sendKeys(qty(),v.qty.toString())
    }else{
      for(int j=1;j<v.qty;j++){
        click(x("//div[contains(@class,'pd-qty')]/button[normalize-space(.)='+']"))
        W.verifyEqual(value(qty()),(j+1).toString())
      }
    }
    W.verifyEqual(value(qty()),v.qty.toString());click(css('.pd-actions .pd-add-cart'))
    visible(x("//*[not(*) and contains(normalize-space(.),'Đã thêm "+v.qty+" sản phẩm vào giỏ')]"))
  }
  TestObject cartRow(Map v){x(rowPath(v))}
  String rowPath(Map v){"//div[contains(concat(' ',normalize-space(@class),' '),' ivy-cart-item ') and .//a[contains(@class,'ivy-item-name') and @href='/product/"+v.id+"'] and .//p[contains(@class,'ivy-item-variant') and contains(.,'Màu: "+v.color+"') and contains(.,'Size: "+v.size+"')]]"}
  void cartPage(){go('/cart',css('.ivy-cart-page'))}
  List dbCart(Map a){sql("SELECT SanPhamId,KichCo,MauSac,SoLuong FROM GioHang WHERE NguoiDungId="+a.id+" ORDER BY SanPhamId,KichCo,MauSac;").readLines().findAll{it}.collect{line->def f=line.split('\t');[id:f[0].toLong(),size:f[1],color:f[2],qty:f[3].toInteger()]}}
  void verifyCart(Map a,List items){
    if(items.isEmpty()){
      visible(css('.ivy-cart-empty'));assert W.getText(css('.ivy-cart-empty')).contains('Giỏ hàng trống')
      visible(css(".ivy-cart-empty a[href='/products']"));W.verifyEqual(W.getText(css('.cart-link .cart-badge')),'0');assert dbCart(a).isEmpty();return
    }
    for(Map v:items){
      def row=cartRow(v);visible(row)
      String xp=rowPath(v)
      visible(x(xp+"[.//div[contains(@class,'ivy-qty-control')]/input[@value='"+v.qty+"']]"))
      assert money(W.getText(x(xp+"//p[contains(@class,'cart-item-meta')]")))==v.price
      assert money(W.getText(x(xp+"//span[contains(@class,'ivy-item-total')]")))==v.price*v.qty
      assert W.getText(x(xp+"//a[contains(@class,'ivy-item-name')]"))==sql("SELECT TenSanPham FROM SanPham WHERE Id="+v.id+";")
    }
    assert W.findWebElements(css('.ivy-cart-item'),5).size()==items.size()
    assert summary('Tạm tính')==items.sum{it.price*it.qty}
    assert summary('Tổng sản phẩm')==items.sum{it.qty}
    assert dbCart(a).toSet()==items.collect{[id:it.id,size:it.size,color:it.color,qty:it.qty]}.toSet()
  }
  TestObject cartQtyBtn(Map v,String sign){x(rowPath(v)+"//div[contains(@class,'ivy-qty-control')]/button[normalize-space(.)='"+sign+"']")}
  void removeLine(Map v){click(x(rowPath(v)+"//button[@aria-label='Xóa']"));W.waitForElementNotPresent(cartRow(v),20)}
  void goCheckout(){cartPage();click(css('.ivy-btn-order'));visible(css('.ivy-checkout-right'));W.verifyEqual(W.getUrl(),base+'/checkout')}
  void assertCheckout(List items,long ship=0L,long disc=0L){
    visible(css('.ivy-checkout-right .ivy-summary-box'))
    assert W.findWebElements(css('.checkout-summary-item'),5).size()==items.size()
    items.each{v->
      String name=sql("SELECT TenSanPham FROM SanPham WHERE Id="+v.id+";")
      def line=x("//li[contains(@class,'checkout-summary-item') and strong[normalize-space(.)='"+name+"'] and div[contains(.,'"+v.size+"') and contains(.,'"+v.color+"')]]")
      visible(line);def el=W.findWebElement(line,5)
      assert el.findElement(By.cssSelector('.checkout-summary-quantity')).text==v.qty.toString()
      assert money(el.findElement(By.cssSelector('.checkout-summary-price')).text)==v.price
    }
    long sub=items.sum{it.price*it.qty};assert summary('Tạm tính')==sub;assert summary('Phí vận chuyển')==ship;assert summary('Tiền thanh toán')==sub+ship-disc
  }
  void cleanupAccount(Map a){
    if(!a)return
    assert a.email==~ /qa-order-[a-z0-9]+@kidstyle\.test/;assert a.id==~ /[1-9][0-9]*/
    assert sql("SELECT COUNT(*) FROM NguoiDung WHERE Id="+a.id+" AND Email="+q(a.email)+" AND VaiTro='user';")=='1'
    // Exact synthetic-account cleanup: release only reservations still owned by its cart rows.
    sql("START TRANSACTION; UPDATE TonKhoBienThe v JOIN (SELECT SanPhamId,KichCo,MauSac,SUM(SoLuong) qty FROM GioHang WHERE NguoiDungId="+a.id+" AND GiuDenLuc IS NOT NULL GROUP BY SanPhamId,KichCo,MauSac) c ON v.SanPhamId=c.SanPhamId AND v.KichCo=c.KichCo AND v.MauSac=c.MauSac SET v.SoLuongDaGiu=GREATEST(0,v.SoLuongDaGiu-c.qty); DELETE FROM GioHang WHERE NguoiDungId="+a.id+"; UPDATE NguoiDung SET TrangThai=0,RefreshToken=NULL,RefreshTokenExpiry=NULL WHERE Id="+a.id+" AND Email="+q(a.email)+" AND VaiTro='user'; COMMIT;")
    assert dbCart(a).isEmpty()
  }
  @Keyword
  void runCart(int tc){
    QaFixtures.guard();Map a=QaFixtures.account(newAccount()), other=null
    Map one=item(p1(),'110',white,1), two=item(p1(),'110',white,2), blue=item(p1(),'110','Xanh dương',1), polo=item(p2(),'120',white,1), shoe=item(p12(),'29','Đen',1)
    long initialHold=hold(p1(),'110',white)
    openSession(a)
    try{
      switch(tc){
        case 1: cartPage();verifyCart(a,[]);break
        case 2: addCart(one);cartPage();verifyCart(a,[one]);break
        case 3: addCart(one);addCart(one);cartPage();verifyCart(a,[two]);break
        case 4: addCart(one);addCart(blue);cartPage();verifyCart(a,[one,blue]);break
        case 5: addCart(one);cartPage();verifyCart(a,[one]);click(cartQtyBtn(one,'+'));verifyCart(a,[two]);W.refresh();verifyCart(a,[two]);break
        case 6: addCart(two);cartPage();verifyCart(a,[two]);click(cartQtyBtn(two,'−'));verifyCart(a,[one]);break
        case 7: addCart(one);cartPage();verifyCart(a,[one]);assert !W.findWebElement(cartQtyBtn(one,'−'),5).isEnabled();assert W.findWebElement(x(rowPath(one)+"//div[contains(@class,'ivy-qty-control')]/input"),5).getAttribute('readonly')!=null;verifyCart(a,[one]);break
        case 8: assert available(p12(),'29','Đen')==1L;addCart(shoe);cartPage();verifyCart(a,[shoe]);assert !W.findWebElement(cartQtyBtn(shoe,'+'),5).isEnabled();assert summary('Tạm tính')==199000L;verifyCart(a,[shoe]);break
        case 9: addCart(one);addCart(polo);cartPage();verifyCart(a,[one,polo]);removeLine(one);verifyCart(a,[polo]);break
        case 10: addCart(one);cartPage();verifyCart(a,[one]);assert hold(p1(),'110',white)==initialHold+1;removeLine(one);verifyCart(a,[]);W.refresh();verifyCart(a,[]);assert hold(p1(),'110',white)==initialHold;break
        case 11: addCart(two);addCart(polo);cartPage();verifyCart(a,[two,polo]);assert summary('Tạm tính')==447000L;break
        case 12: addCart(one);cartPage();verifyCart(a,[one]);W.refresh();verifyCart(a,[one]);click(css(".ivy-cart-continue a[href='/products']"));visible(css('.plp-total'));cartPage();verifyCart(a,[one]);break
        case 13: addCart(one);cartPage();verifyCart(a,[one]);W.takeScreenshot();W.closeBrowser();other=QaFixtures.account(newAccount());openSession(other);cartPage();verifyCart(other,[]);assert dbCart(a)==[[id:one.id,size:one.size,color:one.color,qty:1]];break
        case 14: addCart(one);goCheckout();assertCheckout([one]);break
        default: assert false:'Unknown TS20'
      }
      W.takeScreenshot()
    }finally{try{cleanupAccount(a);cleanupAccount(other);assert hold(p1(),'110',white)==initialHold}finally{W.closeBrowser()}}
  }
  TestObject province(){x("//select[option[normalize-space(.)='Tỉnh/Thành phố']]")}
  TestObject district(){x("//select[option[normalize-space(.)='Quận/Huyện']]")}
  TestObject ward(){x("//select[option[normalize-space(.)='Phường/xã']]")}
  void addressNew(Map a){
    type(ph('Họ tên'),a.name);type(ph('Số điện thoại'),a.phone)
    selectFirst(province(),"//select[option[normalize-space(.)='Tỉnh/Thành phố']]/option[@value!='']")
    selectFirst(district(),"//select[option[normalize-space(.)='Quận/Huyện']]/option[@value!='']")
    selectFirst(ward(),"//select[option[normalize-space(.)='Phường/xã']]/option[@value!='']")
    type(ph('Số nhà, tên đường'),'QA nội bộ '+a.name);shippingReady()
  }
  void shippingReady(){
    def s=x("//label[.//input[@name='shipping'] and contains(normalize-space(.),'Giao hàng nội bộ')]")
    visible(s);click(s);assert W.findWebElements(css("input[name='shipping']"),5).size()==1
    assert summary('Phí vận chuyển')==30000L
    click(x("//label[.//input[@name='payment'] and contains(normalize-space(.),'COD')]"))
  }
  void applyPromo(String code){type(ph('Mã giảm giá'),code);click(b('ÁP DỤNG'))}
  void validPromo(String code,long discount){applyPromo(code);visible(css('.ivy-promo-applied'));assert W.getText(css('.ivy-promo-applied')).contains(code);assert summary('Giảm giá '+code)==discount}
  void invalidPromo(String code,String error,List items){applyPromo(code);visible(x("//div[contains(@class,'ivy-error') and contains(normalize-space(.),'"+error+"')]"));W.verifyElementNotPresent(css('.ivy-promo-applied'),1);assertCheckout(items,30000L)}
  String createPromo(int tc){
    String code='QA-RUN-TS21-'+nonce();QaFixtures.coupon(code,'percent',10,tc==12?200000:100000,tc==14?1:100)
    if(tc==11)sql("UPDATE MaGiamGia SET NgayBatDau=UTC_TIMESTAMP()-INTERVAL 2 DAY,NgayKetThuc=UTC_TIMESTAMP()-INTERVAL 1 DAY WHERE MaCoupon="+q(code)+";")
    if(tc==14)sql("UPDATE MaGiamGia SET DaSuDung=1 WHERE MaCoupon="+q(code)+";")
    code
  }
  void seedAddress(Map a,String who){
    // Exact names from existing local QA address, normalize against options in subsequent UI.
    def parts=sql("SELECT TinhThanh,QuanHuyen,PhuongXa FROM DiaChi d JOIN NguoiDung u ON u.Id=d.NguoiDungId WHERE u.Email='customer1@kidstyle.test' ORDER BY d.Id LIMIT 1;").split('\t')
    assert parts.size()==3
    sql("INSERT INTO DiaChi(NguoiDungId,HoTen,SoDienThoai,TinhThanh,QuanHuyen,PhuongXa,DiaChiCuThe,LaMacDinh) VALUES("+a.id+","+q(who)+","+q(a.phone)+","+q(parts[0])+","+q(parts[1])+","+q(parts[2])+","+q('QA sổ '+who)+",1);")
  }
  void reviewOrder(){click(css('.ivy-btn-complete'));visible(css('.ivy-modal-card'))}
  void cancelCreated(Map a,String code){
    if(!code)return
    checkCustomerOrder(code,'pending')
    click(x("//div[contains(@class,'order-card') and .//span[contains(@class,'order-id') and normalize-space(.)='#"+code+"']]//button[contains(normalize-space(.),'Hủy đơn')]"))
    W.waitForAlert(10);W.acceptAlert();checkCustomerOrder(code,'cancelled')
    assert sql("SELECT TrangThai FROM DonHang WHERE NguoiDungId="+a.id+" AND MaDonHang="+q(code)+";")=='cancelled'
  }
  @Keyword
  void runCheckout(int tc){
    QaFixtures.guard();Map a=QaFixtures.account(newAccount()), other=null, product=null
    String coupon=null,orderCode=null
    boolean orderTest=tc in [16,17]
    if(orderTest)product=QaFixtures.product('QA-FX-TS21-'+nonce(),'Áo QA COD '+nonce(),8,129000)
    long id=orderTest?Long.parseLong(product.id):p1()
    int count=tc==12?1:tc==13?5:2
    List items=[item(id,'110',white,count)]
    long stockBefore=actualStock(id,'110',white),heldBefore=hold(id,'110',white),usedBefore=used()
    openSession(a)
    try{
      if(tc==18){W.navigateToUrl(base+'/checkout');visible(css('.ivy-cart-empty'));W.verifyElementNotPresent(css('.ivy-btn-complete'),1);assert orderCount(a)==0;return}
      if(tc in [2,3]){
        other=QaFixtures.account(newAccount());seedAddress(a,'QA địa chỉ '+a.name);seedAddress(other,'QA địa chỉ '+other.name)
      }
      addCart(items.first());goCheckout()
      if(tc==1){assertCheckout(items);assert summary('Tạm tính')==258000L;return}
      if(tc==2){
        visible(x("//label[.//input[@type='radio'] and contains(normalize-space(.),'QA địa chỉ "+a.name+"')]"))
        assert !W.getText(css('.ivy-checkout-left')).contains(other.name)
        W.verifyEqual(value(ph('Họ tên')),'QA địa chỉ '+a.name);W.verifyEqual(value(ph('Số điện thoại')),a.phone);W.verifyEqual(value(ph('Số nhà, tên đường')),'QA sổ QA địa chỉ '+a.name)
        shippingReady();assertCheckout(items,30000L);return
      }
      if(tc==3){click(b('+ Nhập địa chỉ mới'));W.verifyEqual(value(ph('Số nhà, tên đường')),'')}
      addressNew(a);assertCheckout(items,30000L)
      switch(tc){
        case 3: reviewOrder();assert W.getText(css('.ivy-modal-card')).contains('QA nội bộ '+a.name);click(b('Quay lại sửa'));assert orderCount(a)==0;break
        case 4: clearSearch(ph('Họ tên'));click(css('.ivy-btn-complete'));visible(x("//div[contains(@class,'ivy-error') and contains(.,'Vui lòng nhập họ tên')]"));break
        case 5: clearSearch(ph('Số điện thoại'));click(css('.ivy-btn-complete'));visible(x("//div[contains(@class,'ivy-error') and contains(.,'Vui lòng nhập số điện thoại')]"));break
        case 6: type(ph('Số điện thoại'),'abc123');click(css('.ivy-btn-complete'));visible(x("//div[contains(@class,'ivy-error') and contains(.,'Số điện thoại không hợp lệ')]"));break
        case 7: clearSearch(ph('Số nhà, tên đường'));click(css('.ivy-btn-complete'));visible(x("//div[contains(@class,'ivy-error') and contains(.,'Vui lòng nhập địa chỉ')]"));break
        case 8: assert summary('Phí vận chuyển')==30000L;break
        case 9: validPromo('QA10',25800L);assertCheckout(items,30000L,25800L);break
        case 10: invalidPromo('QA-MISSING-999','không tồn tại',items);break
        case 11: coupon=createPromo(tc);invalidPromo(coupon,'hết hạn',items);break
        case 12: coupon=createPromo(tc);invalidPromo(coupon,'Đơn hàng tối thiểu',items);break
        case 13: validPromo('QA10',50000L);assertCheckout(items,30000L,50000L);break
        case 14: coupon=createPromo(tc);invalidPromo(coupon,'hết lượt',items);break
        case 15: validPromo('QA10',25800L);assertCheckout(items,30000L,25800L);click(b('Bỏ mã'));W.verifyElementNotPresent(css('.ivy-promo-applied'),2);assertCheckout(items,30000L);break
        case 16: case 17:
          validPromo('QA10',25800L);assertCheckout(items,30000L,25800L);reviewOrder()
          def confirm=x("//div[contains(@class,'ivy-modal-card')]//button[normalize-space(.)='Xác nhận đặt hàng']")
          if(tc==17){W.doubleClick(confirm)}else click(confirm)
          visible(x("//h1[normalize-space(.)='Đặt hàng thành công!']"))
          orderCode=W.getText(x("//div[contains(@class,'ivy-info-row') and span[normalize-space(.)='Mã đơn hàng']]/strong"));assert orderCode
          assert orderCount(a)==1
          assert sql("SELECT COUNT(*) FROM DonHang WHERE NguoiDungId="+a.id+" AND MaDonHang="+q(orderCode)+" AND TongTien=262200 AND TamTinh=258000 AND PhiVanChuyen=30000 AND GiamGia=25800 AND TrangThai='pending' AND PhuongThucThanhToan='COD' AND MaGiamGia='QA10';")=='1'
          assert sql("SELECT COUNT(*) FROM ChiTietDonHang d JOIN DonHang o ON o.Id=d.DonHangId WHERE o.NguoiDungId="+a.id+" AND o.MaDonHang="+q(orderCode)+" AND d.SanPhamId="+id+" AND d.SoLuong=2 AND d.DonGia=129000;")=='1'
          assert dbCart(a).isEmpty();assert actualStock(id,'110',white)==stockBefore-2;assert hold(id,'110',white)==heldBefore;assert used()==usedBefore+1
          click(css('.ivy-order-completed__actions .ivy-btn-primary'));checkCustomerOrder(orderCode,'pending');assert orderCount(a)==1;W.takeScreenshot()
          cancelCreated(a,orderCode);assert actualStock(id,'110',white)==stockBefore;assert used()==usedBefore;break
        default: assert false:'Unknown TS21'
      }
      if(!orderTest){assert orderCount(a)==0;assert actualStock(id,'110',white)==stockBefore;assert used()==usedBefore}
      W.takeScreenshot()
    }finally{
      try{cleanupAccount(a);cleanupAccount(other);if(coupon){assert coupon.startsWith('QA-RUN-TS21-');sql("UPDATE MaGiamGia SET TrangThai=0 WHERE MaCoupon="+q(coupon)+";")};QaFixtures.hide(product)}finally{W.closeBrowser()}
    }
  }
}
