package kidstyle.qa
import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as W
import com.kms.katalon.core.model.FailureHandling as FH
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.util.KeywordUtil

class CustomerAuthChecks extends MarketingChecks {
  String sql(String s){QaFixtures.sql(s)}
  String q(Object s){QaFixtures.q(s)}
  TestObject identifier(){ph('email@example.com hoặc 09xxxxxxxx')}
  TestObject password(){ph('Nhập mật khẩu')}
  TestObject regName(){ph('Nguyễn Văn A')}
  TestObject regEmail(){ph('email@example.com')}
  TestObject regPhone(){ph('09xxxxxxxx')}
  TestObject regPassword(){ph('Tối thiểu 8 ký tự')}
  TestObject regConfirm(){ph('Nhập lại mật khẩu')}
  TestObject agree(){css('.auth-form form input[type=checkbox]')}
  TestObject notice(String message){x("//*[not(*) and contains(normalize-space(.),'"+message+"')]")}
  TestObject profileField(String label){x("//label[starts-with(normalize-space(.),'"+label+"')]/input")}
  long userCount(String email){Long.parseLong(sql("SELECT COUNT(*) FROM NguoiDung WHERE Email="+q(email)+";"))}
  long totalUsers(){Long.parseLong(sql("SELECT COUNT(*) FROM NguoiDung;"))}
  String seedHash(){sql("SELECT SHA2(MatKhauHash,256) FROM NguoiDung WHERE Email='customer1@kidstyle.test';")}
  Map registrationData(){
    String id=nonce();String phone
    for(int i=0;i<20;i++){
      phone='09'+String.format('%08d',new Random().nextInt(100000000))
      if(sql("SELECT COUNT(*) FROM NguoiDung WHERE SoDienThoai="+q(phone)+";")=='0')return [name:'Khách ĐK QA '+id,email:'reg-'+id.toLowerCase()+'@kidstyle.test',phone:phone,password:'QA-Test!'+id]
    }
    assert false:'Unable to allocate unique QA phone'
  }
  Map loginFixture(){
    Map a=newAccount()
    assert sql("SELECT COUNT(*) FROM NguoiDung WHERE SoDienThoai="+q(a.phone)+";")=='0'
    QaFixtures.account(a)
  }
  void registrationPage(){go('/register',regName());visible(regEmail())}
  void loginPage(){go('/login',identifier());visible(password())}
  void enterReg(Map a,Map overrides=[:],boolean accept=true){
    def v=[name:a.name,email:a.email,phone:a.phone,password:a.password,confirm:a.password]+overrides
    [[regName(),v.name],[regEmail(),v.email],[regPhone(),v.phone],[regPassword(),v.password],[regConfirm(),v.confirm]].each{pair->if(pair[1])type(pair[0],pair[1].toString())}
    if(accept){W.check(agree());assert W.findWebElement(agree(),5).isSelected()}
    else assert !W.findWebElement(agree(),5).isSelected()
  }
  void submitReg(){click(b('Tạo tài khoản'))}
  void assertGuest(){
    ['/account','/orders','/address','/checkout'].each{path->
      W.navigateToUrl(base+path);visible(identifier());W.verifyMatch(W.getUrl(),'.*/login(?:[?#].*)?$',true)
      W.verifyElementNotPresent(x("//h1[normalize-space(.)='Tài khoản của tôi']"),1)
      W.verifyElementNotPresent(css('.order-tracking-page'),1)
    }
  }
  void loginForm(String id,String pw){
    loginPage();if(id)type(identifier(),id);else W.clearText(identifier())
    if(pw)type(password(),pw)
    click(x("//form//button[@type='submit' and normalize-space(.)='Đăng nhập']"))
  }
  void profile(Map a){
    W.navigateToUrl(base+'/account')
    visible(x("//h1[normalize-space(.)='Tài khoản của tôi']"));visible(profileField('Email'))
    W.verifyEqual(value(profileField('Email')),a.email)
    W.verifyEqual(value(profileField('Họ tên')),a.name)
    W.verifyEqual(value(profileField('Số điện thoại')),a.phone)
  }
  void loginGood(Map a,String id=a.email,String pw=a.password){
    loginForm(id,pw)
    visible(notice('Đăng nhập thành công'))
    W.waitForElementNotPresent(password(),20)
    profile(a)
  }
  void logout(){
    def target=x("//section[./h1[normalize-space(.)='Tài khoản của tôi']]/button[normalize-space(.)='Đăng xuất']")
    visible(target);W.scrollToElement(target,10);click(target);visible(identifier())
    W.verifyMatch(W.getUrl(),'.*/login(?:[?#].*)?$',true)
  }
  void rejected(String message){
    visible(notice(message));visible(identifier());W.takeScreenshot()
    W.navigateToUrl(base+'/account');visible(identifier());W.verifyMatch(W.getUrl(),'.*/login(?:[?#].*)?$',true)
  }
  File mockLog(){
    File temp=new File(System.getProperty('java.io.tmpdir'))
    def files=(temp.listFiles()?:[]).findAll{it.isDirectory()&&it.name.startsWith('KidStyle-')}.collect{new File(it,'API.Auth.out.log')}.findAll{it.isFile()}.sort{a,b->b.lastModified()<=>a.lastModified()}
    assert files:'No local Auth mock log'
    files.first()
  }
  String mockLink(Map a,String route){
    assert a.email==~ /(?:reg|qa-order)-[a-z0-9]+@kidstyle\.test/
    assert route in ['verify-email','reset-password']
    File f=mockLog()
    for(int i=0;i<10;i++){
      String raw=f.getText('UTF-8')
      def messages=raw.split('====== EMAIL \\(mock\\) ======').findAll{part->part.readLines().any{line->line.trim()=="To     : "+a.email}}
      for(String msg:messages.reverse()){
        def match=(msg =~ /http:\/\/localhost:5173\/(verify-email|reset-password)\?token=([a-f0-9]{64})/)
        while(match.find()){if(match.group(1)==route)return base+'/'+route+'?token='+match.group(2)}
      }
      W.delay(1)
    }
    KeywordUtil.markErrorAndStop('BLOCKED [ĐK]: không tìm thấy link đúng tài khoản QA trong email mock local.')
    ''
  }
  String requestQaOtp(Map a){
    assert (a.email==~ /reg-[a-z0-9]+@kidstyle\.test/) || a.email=='customer1@kidstyle.test' // local seed duplicate-email regression only
    assert base.startsWith('http://localhost:')
    assert value(regEmail()).trim().equalsIgnoreCase(a.email)
    click(b('Nhận OTP'))
    visible(x("//div[contains(normalize-space(.),'Đã gửi OTP tới') and strong]"))
    File f=mockLog()
    for(int i=0;i<12;i++){
      def messages=f.getText('UTF-8').split('====== EMAIL \\(mock\\) ======').findAll{part->part.readLines().any{line->line.trim()=="To     : "+a.email}}
      for(String msg:messages.reverse()){
        def match=(msg =~ /(?s)>\s*([1-9][0-9]{5})\s*<\/div>/)
        if(match.find())return match.group(1)
      }
      W.delay(1)
    }
    KeywordUtil.markErrorAndStop('BLOCKED [ĐK]: Không nhận được OTP cho email QA từ mock local.')
    ''
  }
  void enterOtpIfRequired(Map a){
    if(W.verifyElementPresent(b('Nhận OTP'),2,FH.OPTIONAL))type(ph('6 chữ số'),requestQaOtp(a))
  }
  void verifyRegistration(Map a){
    visible(notice('Đăng ký thành công'));visible(identifier())
    assert userCount(a.email)==1
    assert sql("SELECT COUNT(*) FROM NguoiDung WHERE Email="+q(a.email)+" AND BINARY HoTen="+q(a.name)+" AND SoDienThoai="+q(a.phone)+" AND BINARY Email="+q(a.email)+";")=='1'
    if(sql("SELECT EmailDaXacThuc FROM NguoiDung WHERE Email="+q(a.email)+";")=='0'){
      String link=mockLink(a,'verify-email');W.navigateToUrl(link);visible(x("//h2[normalize-space(.)='Xác thực thành công!']"))
      assert sql("SELECT EmailDaXacThuc FROM NguoiDung WHERE Email="+q(a.email)+";")=='1'
    }
    loginGood(a);assert userCount(a.email)==1
  }
  void disableQA(Map a){
    if(!a)return
    assert a.email==~ /(?:reg|qa-order)-[a-z0-9]+@kidstyle\.test/
    sql("UPDATE NguoiDung SET TrangThai=0,RefreshToken=NULL,RefreshTokenExpiry=NULL WHERE Email="+q(a.email)+" AND VaiTro='user';")
  }
  @Keyword
  void runRegister(int tc){
    QaFixtures.guard();Map a=registrationData();long before=totalUsers();String fingerprint=seedHash()
    W.openBrowser('');W.maximizeWindow()
    try{
      registrationPage()
      switch(tc){
        case 1: enterReg(a);enterOtpIfRequired(a);submitReg();verifyRegistration(a);break
        case 2: submitReg();visible(notice('Vui lòng nhập đầy đủ thông tin'));break
        case 3: enterReg(a,[name:'']);submitReg();visible(notice('Vui lòng nhập đầy đủ thông tin'));break
        case 4: enterReg(a,[email:'abc@']);submitReg();visible(notice('Email không hợp lệ'));break
        case 5: enterReg(a,[email:'customer1@kidstyle.test']);enterOtpIfRequired([email:'customer1@kidstyle.test']);submitReg();visible(notice('Email đã được sử dụng'));assert seedHash()==fingerprint;assert userCount('customer1@kidstyle.test')==1;break
        case 6: enterReg(a,[phone:'']);submitReg();visible(notice('Vui lòng nhập đầy đủ thông tin'));break
        case 7: enterReg(a,[phone:'123']);submitReg();visible(notice('Số điện thoại không hợp lệ'));break
        case 8: enterReg(a,[password:'Abc123!',confirm:'Abc123!']);submitReg();visible(notice('Mật khẩu cần tối thiểu 8 ký tự'));break
        case 9: enterReg(a,[confirm:'QA-other!123']);submitReg();visible(notice('Mật khẩu xác nhận không khớp'));break
        case 10: enterReg(a,[:],false);submitReg();visible(notice('Vui lòng đồng ý điều khoản sử dụng'));break
        case 11: enterReg(a,[name:'  '+a.name+'  ',email:a.email.toUpperCase()]);enterOtpIfRequired(a);submitReg();verifyRegistration(a);break
        case 12:
          if(!W.verifyElementPresent(b('Nhận OTP'),2,FH.OPTIONAL)){W.takeScreenshot();KeywordUtil.markErrorAndStop('BLOCKED [ĐK]: VITE_REQUIRE_OTP_REGISTER không bật, không có nút nhận OTP.')}
          enterReg(a)
          String otp=requestQaOtp(a)
          type(ph('6 chữ số'),'000000');submitReg()
          visible(notice('Mã OTP không đúng hoặc đã hết hạn'));visible(regName())
          assert userCount(a.email)==0 && totalUsers()==before
          W.takeScreenshot()
          type(ph('6 chữ số'),otp);submitReg();verifyRegistration(a)
          assert sql("SELECT EmailDaXacThuc FROM NguoiDung WHERE Email="+q(a.email)+";")=='1'
          break
        default: assert false:'Unknown TS16'
      }
      if(tc in [1,11,12]){assert totalUsers()==before+1L}
      else{visible(regName());assert userCount(a.email)==0;assert totalUsers()==before}
      assert seedHash()==fingerprint
      W.takeScreenshot()
    }finally{try{disableQA(a)}finally{W.closeBrowser()}}
  }
  @Keyword
  void runLogin(int tc){
    QaFixtures.guard();Map a=null
    W.openBrowser('');W.maximizeWindow()
    try{
      if(tc in [1,2,3,6,8,9,12])a=loginFixture()
      switch(tc){
        case 1: loginGood(a);break
        case 2: loginGood(a,a.phone);break
        case 3: loginForm(a.email,'QA-Wrong!123');rejected('Mật khẩu không đúng');assert sql("SELECT SoLanDangNhapSai FROM NguoiDung WHERE Email="+q(a.email)+";")=='1';break
        case 4: assert userCount('qa-unknown@kidstyle.test')==0;loginForm('qa-unknown@kidstyle.test','QA-Fake!123');rejected('Tài khoản hoặc mật khẩu không đúng');break
        case 5: loginForm('','QA-Fake!123');rejected('Vui lòng nhập đầy đủ thông tin');break
        case 6: loginForm(a.email,'');rejected('Vui lòng nhập đầy đủ thông tin');break
        case 7:
          loginPage();type(password(),'QA-Demo!123');W.verifyEqual(W.getAttribute(password(),'type'),'password')
          click(css("button[aria-label='Hiện mật khẩu']"));W.verifyEqual(W.getAttribute(password(),'type'),'text');W.verifyEqual(value(password()),'QA-Demo!123')
          click(css("button[aria-label='Ẩn mật khẩu']"));W.verifyEqual(W.getAttribute(password(),'type'),'password');W.verifyEqual(value(password()),'QA-Demo!123');W.clearText(password());W.verifyEqual(value(password()),'');break
        case 8:
          loginGood(a);W.refresh();visible(profileField('Email'));W.verifyEqual(value(profileField('Email')),a.email);W.verifyEqual(value(profileField('Họ tên')),a.name)
          W.navigateToUrl(base+'/orders');visible(css('.user-details'));assert W.getText(css('.user-details')).contains(a.name);break
        case 9:
          loginGood(a);logout();W.navigateToUrl(base+'/account');visible(identifier());W.back();W.waitForElementVisible(identifier(),15);W.verifyElementNotPresent(profileField('Email'),2);assertGuest();break
        case 10: assertGuest();break
        case 11:
          loginPage();click(x("//a[@href='/forgot-password']"));visible(ph('email@example.com'))
          long before=Long.parseLong(sql("SELECT COUNT(*) FROM passwordresettoken;"))
          type(ph('email@example.com'),'abc@');click(b('Gửi link đặt lại'));visible(notice('Email không hợp lệ'));visible(ph('email@example.com'));assert Long.parseLong(sql("SELECT COUNT(*) FROM passwordresettoken;"))==before;break
        case 12:
          loginPage();click(x("//a[@href='/forgot-password']"));visible(ph('email@example.com'));type(ph('email@example.com'),a.email);click(b('Gửi link đặt lại'));visible(x("//h2[normalize-space(.)='Đã gửi email']"))
          String reset=mockLink(a,'reset-password');String fresh='QA-New!'+nonce()
          W.navigateToUrl(reset);visible(css('.auth-page input[type=password]'));type(x("(//div[contains(@class,'auth-page')]//input[@type='password'])[1]"),fresh);type(x("(//div[contains(@class,'auth-page')]//input[@type='password'])[2]"),fresh);click(b('Đặt lại mật khẩu'));visible(x("//h2[normalize-space(.)='Thành công!']"))
          loginForm(a.email,a.password);rejected('Mật khẩu không đúng')
          loginGood(a,a.email,fresh);logout()
          W.navigateToUrl(reset);visible(css('.auth-page input[type=password]'));type(x("(//div[contains(@class,'auth-page')]//input[@type='password'])[1]"),'QA-Again!123');type(x("(//div[contains(@class,'auth-page')]//input[@type='password'])[2]"),'QA-Again!123');click(b('Đặt lại mật khẩu'));visible(notice('Link đặt lại không hợp lệ hoặc đã hết hạn'))
          loginGood(a,a.email,fresh);break
        default: assert false:'Unknown TS17'
      }
      W.takeScreenshot()
    }finally{try{disableQA(a)}finally{W.closeBrowser()}}
  }
}
