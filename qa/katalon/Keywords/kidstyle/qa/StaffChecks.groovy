package kidstyle.qa
import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as W
import com.kms.katalon.core.model.FailureHandling as FH
import com.kms.katalon.core.testobject.TestObject
import org.openqa.selenium.By

class StaffChecks extends MarketingChecks {
  String sql(String s){QaFixtures.sql(s)}
  String q(Object s){QaFixtures.q(s)}
  String superFingerprint(){sql("SELECT SHA2(GROUP_CONCAT(CONCAT_WS('|',Id,Email,HoTen,MatKhauHash,VaiTroId,TrangThai,LaSuperAdmin) ORDER BY Id),256) FROM NhanVien WHERE LaSuperAdmin=1;")}
  String systemRoles(){sql("SELECT SHA2(GROUP_CONCAT(CONCAT_WS('|',v.Id,v.MaVaiTro,v.TrangThai,x.QuyenHanId) ORDER BY v.Id,x.QuyenHanId),256) FROM VaiTro v LEFT JOIN VaiTro_QuyenHan x ON x.VaiTroId=v.Id WHERE v.MaVaiTro IN ('admin','warehouse_manager','sales_staff','marketing_staff');")}
  Map staffFixture(String role='warehouse_manager',boolean active=true,boolean insert=true){
    String s=nonce();Map a=[name:'QA Staff '+s,email:'staff-qa-'+s.toLowerCase()+'@kidstyle.test',password:'QA-Test!'+s,phone:'09'+String.format('%08d',new Random().nextInt(100000000)),role:role]
    if(insert){
      String encoded=a.password.getBytes('UTF-8').encodeBase64().toString()
      String hash=QaFixtures.run(['C:/xampp/php/php.exe'],"<?php echo password_hash(base64_decode('"+encoded+"'), PASSWORD_BCRYPT, array('cost'=>12));")
      assert hash.startsWith('$2')
      sql("INSERT INTO NhanVien(Email,MatKhauHash,HoTen,SoDienThoai,VaiTroId,TrangThai,LaSuperAdmin,GhiChu) SELECT "+q(a.email)+","+q(hash)+","+q(a.name)+","+q(a.phone)+",Id,"+(active?1:0)+",0,'QA-FX-TS14' FROM VaiTro WHERE MaVaiTro="+q(role)+";")
      assert staffCount(a.email)==1
    }
    a
  }
  long staffCount(String email){Long.parseLong(sql("SELECT COUNT(*) FROM NhanVien WHERE Email="+q(email)+";"))}
  TestObject sr(String email){x("//table[contains(@class,'sm-table')]//tr[.//div[@class='sm-user-email' and normalize-space(.)='"+email+"']]")}
  TestObject sf(String label,String tag='input'){x("//div[contains(@class,'sm-modal-body')]//div[label[starts-with(normalize-space(.),'"+label+"')]]/"+tag)}
  void staffPage(){go('/admin/staff',ph('Tìm theo tên, email hoặc số điện thoại...'));visible(css('.sm-table tbody tr'))}
  void oneStaff(String email){
    visible(x("//table[contains(@class,'sm-table')]/tbody[count(tr)=1]/tr[.//div[@class='sm-user-email' and normalize-space(.)='"+email+"']]"))
  }
  void findStaff(String email){staffPage();type(ph('Tìm theo tên, email hoặc số điện thoại...'),email);oneStaff(email)}
  void editStaff(Map a){findStaff(a.email);click(x("//tr[.//div[@class='sm-user-email' and normalize-space(.)='"+a.email+"']]//button[@aria-label='Sửa nhân viên']"));visible(sf('Họ tên'))}
  void submitStaff(String label){click(x("//div[contains(@class,'sm-modal-footer')]//button[@type='submit']"));W.waitForElementNotPresent(css('.sm-modal-overlay'),30);W.verifyElementNotPresent(css('.sm-modal-overlay'),2)}
  void createStaff(Map a,String email=a.email,String name=a.name){
    staffPage();click(b('Thêm nhân viên'));visible(sf('Họ tên'));type(sf('Email'),email);type(sf('Mật khẩu'),a.password);if(name)type(sf('Họ tên'),name);type(sf('Số điện thoại'),a.phone)
    String id=sql("SELECT Id FROM VaiTro WHERE MaVaiTro="+q(a.role)+";");W.selectOptionByValue(sf('Vai trò','select'),id,false)
  }
  void verifyStaff(Map a,boolean active=true){
    findStaff(a.email)
    String roleName=sql("SELECT TenVaiTro FROM VaiTro WHERE MaVaiTro="+q(a.role)+";")
    String row="//table[contains(@class,'sm-table')]/tbody[count(tr)=1]/tr[.//div[@class='sm-user-email' and normalize-space(.)='"+a.email+"']]"
    visible(x(row+"[.//div[@class='sm-user-name' and normalize-space(.)='"+a.name+"']][.//span[contains(@class,'sm-badge role') and normalize-space(.)='"+roleName+"']][.//span[contains(@class,'sm-badge "+(active?'active':'inactive')+"')]][not(.//span[contains(@class,'sm-badge super')])]"))
    assert sql("SELECT COUNT(*) FROM NhanVien n JOIN VaiTro v ON v.Id=n.VaiTroId WHERE n.Email="+q(a.email)+" AND n.HoTen="+q(a.name)+" AND v.MaVaiTro="+q(a.role)+" AND n.TrangThai="+(active?1:0)+" AND n.LaSuperAdmin=0;")=='1'
  }
  void staffLoginNew(Map a,boolean blocked=false){
    W.closeBrowser();W.openBrowser('');W.maximizeWindow();W.navigateToUrl(base+'/admin/login');visible(ph('Email quản trị'))
    type(ph('Email quản trị'),a.email);type(css('#staff-password'),a.password);click(css("form button[type='submit']"))
    if(blocked){visible(x("//*[not(*) and contains(normalize-space(.),'không còn hoạt động')]"));W.verifyEqual(W.getUrl(),base+'/admin/login');W.navigateToUrl(base+'/admin/staff');visible(ph('Email quản trị'))}
    else{visible(css('.admin-wrapper'));W.verifyMatch(W.getUrl(),'.*/admin/dashboard.*',true);visible(x("//div[contains(@class,'sidebar-footer')]//span[contains(@class,'admin-name') and normalize-space(.)='"+a.name+"']"));W.verifyEqual(W.getText(css('.sidebar-footer .admin-name')),a.name)}
  }
  TestObject roleCard(String role){x("//div[contains(@class,'sm-role-card') and .//div[@class='sm-role-code' and normalize-space(.)='"+role+"']]")}
  void rolePage(){go('/admin/roles',css('.sm-role-grid'));visible(css('.sm-role-card'))}
  void openRole(String role){rolePage();visible(roleCard(role));click(x("//div[contains(@class,'sm-role-card') and .//div[@class='sm-role-code' and normalize-space(.)='"+role+"']]//button[normalize-space(.)='Sửa']"));visible(css('.sm-modal .sm-perm'))}
  String rolesSnapshot(){systemRoles()}
  TestObject setting(String label){x("//label[contains(@class,'settings-field') and span[normalize-space(.)='"+label+"']]/input")}
  void settingsPage(){go('/admin/settings',css(".settings-admin-page[aria-busy='false']"));visible(setting('Tên cửa hàng'))}
  void paymentTab(){click(x("//button[contains(@class,'settings-rail-tab') and .//*[normalize-space(.)='Thanh toán']]"));visible(css('.settings-toggle-card'))}
  TestObject cod(){x("//article[contains(@class,'settings-toggle-card') and .//h4[normalize-space(.)='COD']]//input[@type='checkbox']")}
  TestObject bank(){x("//article[contains(@class,'settings-toggle-card') and .//h4[normalize-space(.)='Chuyển khoản ngân hàng']]//input[@type='checkbox']")}
  String paymentFingerprint(){sql("SELECT SHA2(COALESCE(GROUP_CONCAT(CONCAT(MaCauHinh,':',SHA2(GiaTri,256)) ORDER BY MaCauHinh),'EMPTY'),256) FROM CauHinhCuaHang WHERE NhomCauHinh='payment' OR MaCauHinh IN ('codEnabled','codFee','bankEnabled','bankAccounts');")}
  Map snapshotGeneral(){
    Map m=[:];['storeName','storeSlogan','storeEmail','storePhone','storeAddress'].each{k->String result=sql("SELECT CONCAT('P:',HEX(GiaTri)) FROM CauHinhCuaHang WHERE MaCauHinh="+q(k)+";");m[k]=result}
    m
  }
  void restoreGeneral(Map snapshot){
    if(snapshot==null)return
    snapshot.each{k,v->assert k in ['storeName','storeSlogan','storeEmail','storePhone','storeAddress'];if(v.startsWith('P:')){String hex=v.substring(2);assert hex==~ /[0-9A-F]*/;sql("UPDATE CauHinhCuaHang SET GiaTri="+(hex?"CONVERT(0x"+hex+" USING utf8mb4)":"''")+" WHERE MaCauHinh="+q(k)+";")}else sql("DELETE FROM CauHinhCuaHang WHERE MaCauHinh="+q(k)+" AND NhomCauHinh='general';")}
    assert snapshotGeneral()==snapshot
  }
  void saveGeneral(){click(b('Lưu thông tin'));visible(css('.settings-flash.is-success'))}
  @Keyword
  void runStaff(int tc){
    QaFixtures.guard();String sup=superFingerprint();String roles=systemRoles();Map a=null;String role=null;Map snap=null;Map p=null;Map buyer=null
    adminLogin()
    try{
      switch(tc){
        case 1:
          staffPage();assert W.findWebElements(css('.sm-table .sm-badge.super'),5).size()>0;assert !W.getText(css('.sm-table')).contains('MatKhauHash');assert !W.getText(css('.sm-table')).contains('$2a$');break
        case 2:
          a=staffFixture('warehouse_manager',true,false);createStaff(a);submitStaff('Thêm mới');verifyStaff(a);assert staffCount(a.email)==1;staffLoginNew(a);break
        case 3:
          a=staffFixture('warehouse_manager',true,false);String email=sql("SELECT Email FROM NhanVien WHERE LaSuperAdmin=1 ORDER BY Id LIMIT 1;");long n=staffCount(email);createStaff(a,email);click(css('.sm-modal-footer button[type=submit]'));visible(x("//*[contains(@class,'admin-ui-toast') and contains(normalize-space(.),'Email đã được sử dụng')]"));assert staffCount(email)==n;break
        case 4:
          a=staffFixture('warehouse_manager',true,false);createStaff(a,a.email,'');click(css('.sm-modal-footer button[type=submit]'));visible(x("//*[contains(@class,'admin-ui-toast') and contains(normalize-space(.),'bắt buộc')]"));assert staffCount(a.email)==0;break
        case 5:
          a=staffFixture();editStaff(a);a.name=a.name+' sửa';a.phone='0912345678';type(sf('Họ tên'),a.name);type(sf('Số điện thoại'),a.phone);submitStaff('Cập nhật');verifyStaff(a);editStaff(a);W.verifyEqual(value(sf('Số điện thoại')),a.phone);break
        case 6:
          a=staffFixture();findStaff(a.email);type(ph('Tìm theo tên, email hoặc số điện thoại...'),a.name);oneStaff(a.email);break
        case 7:
          a=staffFixture();findStaff(a.email);click(x("//tr[.//div[@class='sm-user-email' and normalize-space(.)='"+a.email+"']]//button[@aria-label='Vô hiệu hóa nhân viên']"));click(x("//div[@role='dialog']//button[normalize-space(.)='Vô hiệu hóa']"));verifyStaff(a,false);staffLoginNew(a,true);break
        case 8:
          a=staffFixture('warehouse_manager',false);editStaff(a);W.check(css('#sm-staff-active'));submitStaff('Cập nhật');verifyStaff(a,true);staffLoginNew(a);break
        case 9:
          ['admin','warehouse_manager','sales_staff','marketing_staff'].each{r->openRole(r);long n=Long.parseLong(sql("SELECT COUNT(*) FROM VaiTro_QuyenHan x JOIN VaiTro v ON v.Id=x.VaiTroId WHERE v.MaVaiTro="+q(r)+";"));assert W.findWebElements(css('.sm-perm input:checked'),5).size()==n;click(b('Hủy'))};break
        case 10:
          a=staffFixture();staffLoginNew(a);W.navigateToUrl(base+'/admin/inventory');visible(isearch());W.navigateToUrl(base+'/admin/staff');visible(x("//h2[normalize-space(.)='Không có quyền truy cập']"));W.verifyElementNotPresent(css('.sm-table'),2);break
        case 11:
          role='qa_ts14_'+nonce().toLowerCase();sql("INSERT INTO VaiTro(TenVaiTro,MaVaiTro,LaMacDinh,TrangThai) VALUES("+q('QA role '+role)+","+q(role)+",0,1); INSERT INTO VaiTro_QuyenHan(VaiTroId,QuyenHanId) SELECT v.Id,p.Id FROM VaiTro v CROSS JOIN QuyenHan p WHERE v.MaVaiTro="+q(role)+" AND p.MaQuyen='dashboard.view';")
          a=staffFixture(role);openRole(role);def perm=x("//label[contains(@class,'sm-perm') and .//span[@class='sm-perm-name' and normalize-space(.)='Xem tồn kho']]//input");visible(perm);assert !W.findWebElement(perm,5).isSelected();W.check(perm);click(css('.sm-modal-footer button[type=submit]'));W.waitForElementNotPresent(css('.sm-modal-overlay'),30)
          assert sql("SELECT COUNT(*) FROM VaiTro_QuyenHan x JOIN VaiTro v ON v.Id=x.VaiTroId JOIN QuyenHan p ON p.Id=x.QuyenHanId WHERE v.MaVaiTro="+q(role)+" AND p.MaQuyen='inventory.view';")=='1';staffLoginNew(a);W.navigateToUrl(base+'/admin/inventory');visible(isearch());W.navigateToUrl(base+'/admin/staff');visible(x("//h2[normalize-space(.)='Không có quyền truy cập']"));break
        case 12:
          String name=W.getText(css('.sidebar-footer .admin-name'));click(css('.admin-btn'));click(x("//div[@id='staff-account-menu']//a[@href='/admin/profile']"));visible(x("//h1[normalize-space(.)='Hồ sơ nhân viên']"));assert W.getText(css('.content-wrapper')).contains(name);assert W.getText(css('.content-wrapper')).contains('Toàn quyền quản trị');W.verifyEqual(W.getUrl(),base+'/admin/profile');break
        case 13: case 16:
          settingsPage();snap=snapshotGeneral();String old=value(setting('Tên cửa hàng'));String pay=paymentFingerprint();String next='QA KidStyle Demo '+nonce();type(setting('Tên cửa hàng'),next);saveGeneral();settingsPage();W.verifyEqual(value(setting('Tên cửa hàng')),next);assert paymentFingerprint()==pay;type(setting('Tên cửa hàng'),old);saveGeneral();settingsPage();W.verifyEqual(value(setting('Tên cửa hàng')),old);assert paymentFingerprint()==pay;break
        case 14:
          settingsPage();snap=snapshotGeneral();String old=value(setting('Email liên hệ'));type(setting('Email liên hệ'),'abc@');click(b('Lưu thông tin'));visible(css('.settings-flash.is-error'));assert W.getText(css('.settings-flash')).contains('Email liên hệ không hợp lệ');settingsPage();W.verifyEqual(value(setting('Email liên hệ')),old);assert snapshotGeneral()==snap;break
        case 15:
          settingsPage();paymentTab();visible(x("//article[contains(@class,'settings-toggle-card') and .//h4[normalize-space(.)='COD']]//label[contains(@class,'settings-switch')]"));assert W.findWebElement(cod(),5).isSelected():'QA baseline COD must be enabled'
          p=prepareProduct();buyer=QaFixtures.account(newAccount());sql("INSERT INTO GioHang(NguoiDungId,SanPhamId,KichCo,MauSac,SoLuong) VALUES("+buyer.id+","+p.id+",'110','Trắng',1);")
          W.closeBrowser();W.openBrowser('');W.maximizeWindow();loginQA(buyer);W.navigateToUrl(base+'/checkout');visible(x("//label[.//input[@name='payment'] and contains(normalize-space(.),'COD')]"));assert W.findWebElement(x("//label[contains(normalize-space(.),'COD')]/input[@name='payment']"),5).isSelected();break
        default: assert false:'Unknown TS14'
      }
      W.takeScreenshot();assert superFingerprint()==sup;assert systemRoles()==roles
    }finally{
      try{
        if(snap!=null)restoreGeneral(snap)
        if(a){assert a.email==~ /staff-qa-[a-z0-9]+@kidstyle\.test/;sql("UPDATE NhanVien SET TrangThai=0 WHERE Email="+q(a.email)+" AND LaSuperAdmin=0;")}
        if(role){assert role.startsWith('qa_ts14_');sql("UPDATE VaiTro SET TrangThai=0 WHERE MaVaiTro="+q(role)+" AND LaMacDinh=0;")}
        if(buyer&&p){sql("DELETE FROM GioHang WHERE NguoiDungId="+buyer.id+" AND SanPhamId="+p.id+";")};QaFixtures.hide(p)
      }finally{W.closeBrowser()}
    }
  }
}
