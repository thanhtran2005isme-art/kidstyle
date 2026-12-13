package kidstyle.qa
import groovy.json.JsonOutput
import java.util.concurrent.TimeUnit

class QaFixtures {
  static String tag(){UUID.randomUUID().toString().substring(0,8).toUpperCase()}
  static String q(Object v){v==null?'NULL':"CONVERT(0x"+v.toString().getBytes('UTF-8').encodeHex().toString()+" USING utf8mb4) COLLATE utf8mb4_unicode_ci"}
  static String run(List<String> command,String input=''){
    def p=new ProcessBuilder(command).redirectErrorStream(true).start()
    def out=new ByteArrayOutputStream()
    Thread reader=Thread.start{p.inputStream.transferTo(out)}
    p.outputStream.withCloseable{it.write(input.getBytes('UTF-8'))}
    if(!p.waitFor(25,TimeUnit.SECONDS)){p.destroyForcibly();throw new IllegalStateException('Local QA fixture process timed out')}
    reader.join(2000)
    assert p.exitValue()==0:'Local QA fixture command failed (exit '+p.exitValue()+'): '+(out.toString('UTF-8').readLines().find{it.startsWith('ERROR ')}?.take(180) ?: 'inspect local command')
    out.toString('UTF-8').trim()
  }
  static String sql(String statement){
    assert new File('C:/xampp/mysql/bin/mysql.exe').isFile()
    run(['C:/xampp/mysql/bin/mysql.exe','--no-defaults','--protocol=TCP','--host=127.0.0.1','--port=3306','--user=root','--default-character-set=utf8mb4','--batch','--skip-column-names','--raw','kidstyle'],statement)
  }
  static void guard(){
    assert sql("SELECT COUNT(*) FROM SanPham WHERE MaSanPham='QA-KS-001' AND TenSanPham='Áo thun cotton bé trai';")=='1':'Local seeded QA database required'
    assert sql("SELECT COUNT(*) FROM NhaCungCap WHERE MaNhaCungCap='QA-NCC-01';")=='1'
  }
  static void owned(String key){assert key==~ /QA-FX-[A-Z0-9-]{1,42}/:'Refusing non-fixture key'}
  static Map product(String key,String name,int stock=0,int price=129000,String state='active',List sizes=['110'],String category='ao-be-trai',Integer sale=null){
    owned(key);guard();assert stock>=0 && price>0 && state in ['active','draft'];assert sizes.every{it==~ /[0-9]+/}
    def variants=sizes.collect{[Size:it,Color:'Trắng',Sku:key+'-'+it+'-1']}
    String rows=sizes.withIndex().collect{s,i->"(@p,"+q(s)+","+q('Trắng')+","+(i==0?stock:0)+",50000)"}.join(',')
    def id=sql("""CREATE TEMPORARY TABLE qa_fixture_guard(ok INT NOT NULL CHECK(ok=1)); START TRANSACTION;
      INSERT INTO SanPham (TenSanPham,DanhMucId,DanhMuc,DanhMucPhu,NhomTuoi,GioiTinh,Gia,GiaCu,TonKho,TrangThai,HinhAnh,DanhSachAnh,MoTaNgan,MoTaChiTiet,MaSanPham,Slug,Menu,DanhSachMau,DanhSachSize,BienThe,DangGiamGia)
      SELECT ${q(name)},Id,'Bé trai',TenDanhMuc,'3-5 tuổi','Tre em',${sale?:price},${sale?price:'NULL'},${stock},${q(state)},'/images/qa/shirt.svg','["/images/qa/shirt.svg"]','QA fixture','QA local fixture',${q(key)},${q(key.toLowerCase())},'treem',${q(JsonOutput.toJson(['Trắng']))},${q(JsonOutput.toJson(sizes))},${q(JsonOutput.toJson(variants))},${sale?1:0} FROM DanhMuc WHERE Slug=${q(category)};
      INSERT INTO qa_fixture_guard SELECT ROW_COUNT()=1; SET @p=LAST_INSERT_ID();
      INSERT INTO TonKhoBienThe(SanPhamId,KichCo,MauSac,SoLuong,GiaVonTrungBinh) VALUES ${rows};
      COMMIT; SELECT @p;""")
    assert id==~ /[1-9][0-9]*/
    [key:key,name:name,id:id]
  }
  static Map account(Map a){
    guard();assert a.email==~ /qa-order-[a-z0-9]+@kidstyle\.test/;assert a.password.startsWith('QA-Test!')
    // bcrypt generated locally for this synthetic account; no existing credentials read.
    String encoded=a.password.toString().getBytes('UTF-8').encodeBase64().toString()
    String hash=run(['C:/xampp/php/php.exe'],"<?php echo password_hash(base64_decode('"+encoded+"'), PASSWORD_BCRYPT, array('cost'=>12));")
    assert hash.startsWith('$2')
    String id=sql("INSERT INTO NguoiDung(HoTen,Email,MatKhauHash,SoDienThoai,VaiTro,TrangThai,EmailDaXacThuc) VALUES (${q(a.name)},${q(a.email)},${q(hash)},${q(a.phone)},'user',1,1); SELECT LAST_INSERT_ID();")
    assert id==~ /[1-9][0-9]*/;a+[id:id]
  }
  static Map order(Map a,Map p,int qty=1,String state='pending',String coupon=null){
    owned(p.key);assert a.id==~ /[1-9][0-9]*/;assert p.id==~ /[1-9][0-9]*/;assert qty in 1..12;assert state in ['pending','confirmed','shipping','completed','cancelled'];assert coupon==null||coupon=='QA10'
    String code='KS-'+java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE)+'-'+tag().take(6)
    long subtotal=129000L*qty,ship=0L,discount=coupon?Math.min(subtotal.intdiv(10),50000):0L,total=subtotal+ship-discount
    String movement=state=='cancelled'?'':"UPDATE SanPham SET TonKho=TonKho-${qty},SoLuongDaBan=SoLuongDaBan+${qty} WHERE Id=${p.id} AND MaSanPham=${q(p.key)} AND TonKho>=${qty}; INSERT INTO qa_fixture_guard SELECT ROW_COUNT()=1; UPDATE TonKhoBienThe SET SoLuong=SoLuong-${qty},SoLuongDaBan=SoLuongDaBan+${qty} WHERE SanPhamId=${p.id} AND KichCo='110' AND MauSac='Trắng' AND SoLuong>=${qty}; INSERT INTO qa_fixture_guard SELECT ROW_COUNT()=1;"
    String couponUpdate=coupon&&state!='cancelled'?"UPDATE MaGiamGia SET DaSuDung=DaSuDung+1 WHERE MaCoupon='QA10' AND DaSuDung<SoLuotDung; INSERT INTO qa_fixture_guard SELECT ROW_COUNT()=1;":""
    String id=sql("""CREATE TEMPORARY TABLE qa_fixture_guard(ok INT NOT NULL CHECK(ok=1)); START TRANSACTION;
      INSERT INTO qa_fixture_guard SELECT COUNT(*)=1 FROM NguoiDung WHERE Id=${a.id} AND Email=${q(a.email)};
      ${movement} ${couponUpdate}
      INSERT INTO DonHang(MaDonHang,NguoiDungId,TenNguoiNhan,SoDienThoai,Email,DiaChiGiao,TamTinh,PhiVanChuyen,GiamGia,TongTien,MaGiamGia,PhuongThucThanhToan,TrangThai,GhiChu,NgayXacNhan,NgayGiaoHang,NgayHoanThanh)
      VALUES(${q(code)},${a.id},${q(a.name)},${q(a.phone)},${q(a.email)},${q('QA nội bộ '+a.name)},${subtotal},${ship},${discount},${total},${q(coupon)},'COD',${q(state)},'QA-FX',${state in ['confirmed','shipping','completed']?'UTC_TIMESTAMP()':'NULL'},${state in ['shipping','completed']?'UTC_TIMESTAMP()':'NULL'},${state=='completed'?'UTC_TIMESTAMP()':'NULL'});
      SET @o=LAST_INSERT_ID(); INSERT INTO ChiTietDonHang(DonHangId,SanPhamId,TenSanPham,HinhAnhSP,DonGia,KichCo,MauSac,SoLuong) VALUES(@o,${p.id},${q(p.name)},'/images/qa/shirt.svg',129000,'110','Trắng',${qty});
      COMMIT; SELECT @o;""")
    assert id==~ /[1-9][0-9]*/;[id:id,code:code,total:total,subtotal:subtotal,ship:ship,discount:discount,qty:qty,product:p.name]
  }
  static Map review(Map a,Map p,int rating,String comment,String state='pending'){
    assert comment.startsWith('QA-TS11-');assert rating in 1..5;assert state in ['pending','approved','rejected']
    def o=order(a,p,1,'completed')
    sql("""START TRANSACTION; INSERT INTO DanhGia(SanPhamId,NguoiDungId,TenKhachHang,DonHangId,SoSao,NoiDung,TrangThai,KichCo,MauSac) VALUES(${p.id},${a.id},${q(a.name)},${o.id},${rating},${q(comment)},${q(state)},'110','Trắng');
      UPDATE SanPham SET DiemDanhGia=COALESCE((SELECT ROUND(AVG(SoSao),1) FROM DanhGia WHERE SanPhamId=${p.id} AND TrangThai='approved'),0) WHERE Id=${p.id} AND MaSanPham=${q(p.key)}; COMMIT;""")
    [comment:comment,rating:rating,order:o.code]
  }
  static void hide(Map p){if(p){owned(p.key);sql("UPDATE SanPham SET TrangThai='draft' WHERE Id=${p.id} AND MaSanPham=${q(p.key)};")}}
  static void supplier(String key,String name){
    owned(key);guard();sql("INSERT INTO NhaCungCap(MaNhaCungCap,TenNhaCungCap,Email,TrangThai,GhiChu) VALUES(${q(key)},${q(name)},'ncc@kidstyle.test',1,'QA-FX');")
  }
  static void removeSupplier(String key){owned(key);sql("DELETE FROM NhaCungCap WHERE MaNhaCungCap=${q(key)} AND GhiChu='QA-FX' AND NOT EXISTS(SELECT 1 FROM PhieuNhap WHERE NhaCungCapId=NhaCungCap.Id);")}
  static void coupon(String key,String kind,int val,int min=100000,int limit=100){
    assert key==~ /QA-RUN-[A-Z0-9-]+/;guard();assert kind in ['percent','fixed']
    sql("INSERT INTO MaGiamGia(MaCoupon,LoaiGiamGia,GiaTri,DonToiThieu,SoLuotDung,DaSuDung,NgayBatDau,NgayKetThuc,TrangThai,MoTa) VALUES(${q(key)},${q(kind)},${val},${min},${limit},0,CURDATE()-INTERVAL 1 DAY,CURDATE()+INTERVAL 30 DAY,1,'QA fixture');")
  }
  static void removeReview(Map p,String comment){
    if(!p)return;owned(p.key);assert comment.startsWith('QA-TS11-')
    sql("START TRANSACTION; DELETE FROM DanhGia WHERE SanPhamId=${p.id} AND NoiDung=${q(comment)}; UPDATE SanPham SET DiemDanhGia=COALESCE((SELECT ROUND(AVG(SoSao),1) FROM DanhGia WHERE SanPhamId=${p.id} AND TrangThai='approved'),0) WHERE Id=${p.id} AND MaSanPham=${q(p.key)}; COMMIT;")
  }
  static void category(String name,String slug){
    owned(slug.toUpperCase());guard();assert name.startsWith('QA ')
    sql("INSERT INTO DanhMuc(TenDanhMuc,Slug,MoTa,DanhMucChaId,TrangThai,GioiTinh) SELECT ${q(name)},${q(slug)},'QA fixture',Id,1,'all' FROM DanhMuc WHERE Slug='be-trai';")
    assert sql("SELECT COUNT(*) FROM DanhMuc WHERE Slug=${q(slug)};")=='1'
  }
  static void removeProduct(Map p){
    if(!p)return;owned(p.key)
    // Only remove this exact generated product if unreferenced; otherwise retain draft for audit.
    sql("START TRANSACTION; DELETE FROM TonKhoBienThe WHERE SanPhamId=${p.id} AND EXISTS(SELECT 1 FROM SanPham WHERE Id=${p.id} AND MaSanPham=${q(p.key)}) AND NOT EXISTS(SELECT 1 FROM ChiTietDonHang WHERE SanPhamId=${p.id}) AND NOT EXISTS(SELECT 1 FROM ChiTietPhieuNhap WHERE SanPhamId=${p.id}) AND NOT EXISTS(SELECT 1 FROM TonKho_LichSu WHERE SanPhamId=${p.id}); DELETE FROM SanPham WHERE Id=${p.id} AND MaSanPham=${q(p.key)} AND NOT EXISTS(SELECT 1 FROM ChiTietDonHang WHERE SanPhamId=${p.id}) AND NOT EXISTS(SELECT 1 FROM ChiTietPhieuNhap WHERE SanPhamId=${p.id}) AND NOT EXISTS(SELECT 1 FROM TonKho_LichSu WHERE SanPhamId=${p.id}); COMMIT;")
  }
  static String receipt(Map p,String supplierKey,String supplier,String marker,int qty=5,int cost=60000){
    owned(p.key);owned(supplierKey);assert qty>0 && cost>0
    String code='QA-FX-PN-'+tag()
    sql("""CREATE TEMPORARY TABLE qa_fixture_guard(ok INT NOT NULL CHECK(ok=1)); START TRANSACTION;
      INSERT INTO PhieuNhap(MaPhieu,NhaCungCapId,TenNhaCungCap,NguoiNhap,TongGiaTri,GhiChu,TrangThai) SELECT ${q(code)},Id,${q(supplier)},'QA fixture',${qty*cost},${q(marker)},'done' FROM NhaCungCap WHERE MaNhaCungCap=${q(supplierKey)};
      INSERT INTO qa_fixture_guard SELECT ROW_COUNT()=1; SET @r=(SELECT Id FROM PhieuNhap WHERE MaPhieu=${q(code)});
      INSERT INTO ChiTietPhieuNhap(PhieuNhapId,SanPhamId,TenSanPham,KichCo,MauSac,SoLuong,DonGiaNhap,ThanhTien) VALUES(@r,${p.id},${q(p.name)},'110','Trắng',${qty},${cost},${qty*cost});
      UPDATE SanPham SET TonKho=TonKho+${qty} WHERE Id=${p.id} AND MaSanPham=${q(p.key)} AND TonKho=0; INSERT INTO qa_fixture_guard SELECT ROW_COUNT()=1;
      UPDATE TonKhoBienThe SET SoLuong=SoLuong+${qty},GiaVonTrungBinh=${cost} WHERE SanPhamId=${p.id} AND KichCo='110' AND MauSac='Trắng' AND SoLuong=0; INSERT INTO qa_fixture_guard SELECT ROW_COUNT()=1;
      INSERT INTO TonKho_LichSu(SanPhamId,TenSanPham,LoaiThayDoi,SoLuong,TonKhoTruoc,TonKhoSau,GhiChu,NguoiThucHien) VALUES(${p.id},${q(p.name)},'import',${qty},0,${qty},${q('Phiếu nhập '+code+' / Size 110 / Màu Trắng')},'QA fixture');
      COMMIT;""")
    code
  }
  static Map dashboardOrder(String state='pending'){
    def suffix=tag();def p=product('QA-FX-DASH-'+suffix,'Áo QA dashboard '+suffix,12)
    def a=account([name:'Khách QA '+suffix,email:'qa-order-'+suffix.toLowerCase()+'@kidstyle.test',phone:'09'+String.format('%08d',new Random().nextInt(100000000)),password:'QA-Test!'+suffix])
    def o=order(a,p,1,state);hide(p);o+[fixtureProduct:p,fixtureAccount:a]
  }
}
