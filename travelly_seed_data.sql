BEGIN;

INSERT INTO destinations (id, name, city, country, image_url) VALUES
('d0000000-0000-0000-0000-000000000001','Đà Nẵng & Hội An','Đà Nẵng','Việt Nam','https://images.unsplash.com/photo-1559592413-7cec4d0cae2b?auto=format&fit=crop&w=800&q=80'),
('d0000000-0000-0000-0000-000000000002','Đảo Ngọc Phú Quốc','Phú Quốc','Việt Nam','https://images.unsplash.com/photo-1540555700478-4be289fbecef?auto=format&fit=crop&w=800&q=80'),
('d0000000-0000-0000-0000-000000000003','Hà Giang Loop - Cao Nguyên Đá','Hà Giang','Việt Nam','https://images.unsplash.com/photo-1528127269322-539801943592?auto=format&fit=crop&w=800&q=80'),
('d0000000-0000-0000-0000-000000000004','Vịnh Biển Nha Trang','Nha Trang','Việt Nam','https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=800&q=80'),
('d0000000-0000-0000-0000-000000000005','Vịnh Hạ Long','Quảng Ninh','Việt Nam','https://images.unsplash.com/photo-1528127269322-539801943592?auto=format&fit=crop&w=800&q=80'),
('d0000000-0000-0000-0000-000000000006','Sapa Mờ Sương','Lào Cai','Việt Nam','https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=800&q=80')
ON CONFLICT (id) DO UPDATE SET name=EXCLUDED.name, city=EXCLUDED.city, country=EXCLUDED.country, image_url=EXCLUDED.image_url;

INSERT INTO tours (id, code, title, description, duration, image_url, status, created_at, updated_at) VALUES
('a0000000-0000-0000-0000-000000000001','TOUR-DN-3N2D','Tour Khám Phá Đà Nẵng - Ba Na Hills - Phố Cổ Hội An 3N2Đ','Hành trình trải nghiệm tuyệt vời miền Trung: Chinh phục đỉnh Bà Nà Hills, check-in Cầu Vàng huyền thoại, ngắm hoàng hôn Phố cổ Hội An rực rỡ đèn lồng và thưởng thức ẩm thực đặc sản cao cấp.','3 Ngày 2 Đêm','https://images.unsplash.com/photo-1559592413-7cec4d0cae2b?auto=format&fit=crop&w=800&q=80','PUBLISHED',NOW(),NOW()),
('a0000000-0000-0000-0000-000000000002','TOUR-PQ-4N3D','Tour Thiên Đường Nắng Vàng Phú Quốc 4N3Đ - VinWonders & Safari','Khám phá đảo ngọc Phú Quốc với tour trọn gói: Trải nghiệm cáp treo Hòn Thơm vượt biển dài nhất thế giới, lặn ngắm san hô 4 đảo, vui chơi không giới hạn VinWonders & Vinpearl Safari.','4 Ngày 3 Đêm','https://images.unsplash.com/photo-1540555700478-4be289fbecef?auto=format&fit=crop&w=800&q=80','PUBLISHED',NOW(),NOW()),
('a0000000-0000-0000-0000-000000000003','TOUR-HG-3N2D','Tour Phượt Hà Giang Loop - Mã Pí Lèng - Chinh Phục Cột Cờ Lũng Cú','Trải nghiệm cung đường đèo Mã Pí Lèng huyền thoại, đi thuyền trên dòng sông Nho Quế xanh ngọc bích, giao lưu văn hóa H''Mông tại Bản Lô Lô Chải.','3 Ngày 2 Đêm','https://images.unsplash.com/photo-1528127269322-539801943592?auto=format&fit=crop&w=800&q=80','PUBLISHED',NOW(),NOW()),
('a0000000-0000-0000-0000-000000000004','TOUR-NT-3N2D','Tour Khám Phá Biển Đảo Nha Trang - VinWonders & Đảo Điệp Sơn','Đến với thành phố biển Nha Trang sôi động, check-in con đường đi bộ giữa biển độc đáo tại đảo Điệp Sơn, vui chơi VinWonders và thư giãn tắm bùn khoáng nóng.','3 Ngày 2 Đêm','https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=800&q=80','PUBLISHED',NOW(),NOW()),
('a0000000-0000-0000-0000-000000000005','TOUR-HL-2N1D','Tour Du Thuyền 5 Sao Vịnh Hạ Long - Đảo Titop & Hang Sửng Sốt','Nghỉ dưỡng đẳng cấp trên du thuyền 5 sao lướt sóng qua hàng nghìn hòn đảo đá vôi kỳ vĩ. Chèo thuyền Kayak, chèo SUP, tập Tai Chi buổi sáng và ăn tối buffet hải sản.','2 Ngày 1 Đêm','https://images.unsplash.com/photo-1528127269322-539801943592?auto=format&fit=crop&w=800&q=80','PUBLISHED',NOW(),NOW()),
('a0000000-0000-0000-0000-000000000006','TOUR-SP-3N2D','Tour Sa Pa Săn Mây Fansipan - Bản Cát Cát - Moana Sapa','Săn mây trên Nóc nhà Đông Dương Fansipan ở độ cao 3.143m, dạo bước qua nấc thang bản Cát Cát của người H''Mông và check-in sống ảo tại Moana Sapa.','3 Ngày 2 Đêm','https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=800&q=80','PUBLISHED',NOW(),NOW())
ON CONFLICT (id) DO UPDATE SET title=EXCLUDED.title, description=EXCLUDED.description, duration=EXCLUDED.duration, image_url=EXCLUDED.image_url, status=EXCLUDED.status, updated_at=NOW();

INSERT INTO tour_destinations (tour_id, destination_id) VALUES
('a0000000-0000-0000-0000-000000000001','d0000000-0000-0000-0000-000000000001'),
('a0000000-0000-0000-0000-000000000002','d0000000-0000-0000-0000-000000000002'),
('a0000000-0000-0000-0000-000000000003','d0000000-0000-0000-0000-000000000003'),
('a0000000-0000-0000-0000-000000000004','d0000000-0000-0000-0000-000000000004'),
('a0000000-0000-0000-0000-000000000005','d0000000-0000-0000-0000-000000000005'),
('a0000000-0000-0000-0000-000000000006','d0000000-0000-0000-0000-000000000006')
ON CONFLICT DO NOTHING;

INSERT INTO itineraries (id, tour_id, day_number, title, content) VALUES
('b0000000-0000-0000-0000-000000000001','a0000000-0000-0000-0000-000000000001',1,'Đón Sân Bay - Check-in Biển Mỹ Khê - Ngắm Cầu Rồng Phun Lửa','Xe và HDV đón quý khách tại Sân bay Đà Nẵng. Nhận phòng khách sạn nghỉ ngơi, tự do tắm biển Mỹ Khê. Buổi tối thưởng thức đặc sản Bánh tráng thịt heo 2 đầu da, dạo phố sông Hàn.'),
('b0000000-0000-0000-0000-000000000002','a0000000-0000-0000-0000-000000000001',2,'KDL Bà Nà Hills - Cầu Vàng - Khám Phá Phố Cổ Hội An','Khởi hành đi Bà Nà Hills, di chuyển tuyến cáp treo đạt 4 kỷ lục thế giới. Check-in Cầu Vàng, Làng Pháp, Fantasy Park. Chiều di chuyển tham quan Phố cổ Hội An, thả đèn hoa đăng sông Hoài.'),
('b0000000-0000-0000-0000-000000000003','a0000000-0000-0000-0000-000000000001',3,'Danh Thắng Ngũ Hành Sơn - Mua Sắm Chợ Hàn - Tiễn Đoàn','Tham quan Ngũ Hành Sơn, Chùa Linh Ứng Bán Đảo Sơn Trà. Mua sắm đặc sản chả bò, hải sản khô tại Chợ Hàn. Xe tiễn quý khách ra sân bay Đà Nẵng.'),
('b0000000-0000-0000-0000-000000000004','a0000000-0000-0000-0000-000000000002',1,'Đón Sân Bay Phú Quốc - Check-in Sunset Sanato - Dinh Cậu','Nghỉ dưỡng tại resort 4 sao, ngắm hoàng hôn Sunset Sanato nổi tiếng.'),
('b0000000-0000-0000-0000-000000000005','a0000000-0000-0000-0000-000000000002',2,'Khu Vui Chơi Giải Trí VinWonders & Công Viên Bán Hoang Dã Safari','Khám phá thế giới động vật bán hoang dã và thủy cung Thủy Cung Cung Điện Hải Vương.'),
('b0000000-0000-0000-0000-000000000006','a0000000-0000-0000-0000-000000000002',3,'Tour Cano 4 Đảo Nam Đảo - Lặn San Ho Hòn Mây Rút','Cano đưa quý khách vượt sóng ngắm san hô tự nhiên, tự do bơi lội bãi Sao.'),
('b0000000-0000-0000-0000-000000000007','a0000000-0000-0000-0000-000000000002',4,'Mua Sắm Đặc Sản Ngọc Trai, Nước Mắm - Tiễn Sân Bay','Tham quan cơ sở sản xuất nước mắm truyền thống Khải Hoàn, mua đặc sản.'),
('b0000000-0000-0000-0000-000000000008','a0000000-0000-0000-0000-000000000003',1,'Hà Nội - Thành Phố Hà Giang - Quản Bạ - Yên Minh','Vượt dốc Bắc Sum, ngắm Cổng Trời Quản Bạ và Núi Đôi Cô Tiên.'),
('b0000000-0000-0000-0000-000000000009','a0000000-0000-0000-0000-000000000003',2,'Đèo Mã Pí Lèng - Sông Nho Quế - Cột Cờ Lũng Cú - Đồng Văn','Check-in điểm cực Bắc Cột Cờ Lũng Cú, săn mây đèo Mã Pí Lèng.'),
('b0000000-0000-0000-0000-000000000010','a0000000-0000-0000-0000-000000000003',3,'Chợ Phiên Đồng Văn - Dinh Thự Vua Mèo - Về Hà Nội','Trải nghiệm không khí chợ phiên vùng cao rực rỡ sắc màu.'),
('b0000000-0000-0000-0000-000000000011','a0000000-0000-0000-0000-000000000004',1,'Đón Đoàn - Tháp Bà Ponagar - Tắm Bùn I-Resort','Tham quan văn hóa Chăm Pa và thư giãn suối khoáng.'),
('b0000000-0000-0000-0000-000000000012','a0000000-0000-0000-0000-000000000004',2,'Tour 3 Đảo Vịnh Nha Trang - Lặn Biển Hòn Mun','Lặn biển bằng bình khí hoặc ngắm san hô qua tàu đáy kính.'),
('b0000000-0000-0000-0000-000000000013','a0000000-0000-0000-0000-000000000004',3,'Vui Chơi VinWonders Hòn Tre - Tiễn Đoàn','Thưởng thức Tata Show hoành tráng trước khi ra sân bay Cam Ranh.'),
('b0000000-0000-0000-0000-000000000014','a0000000-0000-0000-0000-000000000005',1,'Check-in Du Thuyền 5 Star - Hang Sửng Sốt - Sunset Party','Thưởng thức tiệc trà chiều ngắm hoàng hôn buông xuống vịnh.'),
('b0000000-0000-0000-0000-000000000015','a0000000-0000-0000-0000-000000000005',2,'Tập Taichi - Chèo Kayak Đảo Titop - Cảng Tuần Châu','Tắm biển bãi Titop và chinh phục đỉnh núi ngắm toàn cảnh vịnh.'),
('b0000000-0000-0000-0000-000000000016','a0000000-0000-0000-0000-000000000006',1,'Hà Nội - Sa Pa - Tham Quan Bản Cát Cát','Trải nghiệm chụp ảnh trang phục dân tộc tại thung lũng Mường Hoa.'),
('b0000000-0000-0000-0000-000000000017','a0000000-0000-0000-0000-000000000006',2,'Chinh Phục Đỉnh Fansipan 3.143m - Moana Check-in','Đi cáp treo ngắm thung lũng mây bồng bềnh.'),
('b0000000-0000-0000-0000-000000000018','a0000000-0000-0000-0000-000000000006',3,'Nhà Thờ Đá Sa Pa - Mua Sắm Chợ Sa Pa - Về Hà Nội','Thưởng thức đồ nướng Sa Pa đặc sắc.')
ON CONFLICT (id) DO UPDATE SET title=EXCLUDED.title, content=EXCLUDED.content, day_number=EXCLUDED.day_number;

INSERT INTO tour_images (id, tour_id, image_url, caption, is_primary, display_order, created_at) VALUES
('c0000000-0000-0000-0000-000000000001','a0000000-0000-0000-0000-000000000001','https://images.unsplash.com/photo-1559592413-7cec4d0cae2b?auto=format&fit=crop&w=1200&q=80','Cầu Vàng Bà Nà Hills bồng bềnh mây trắng',TRUE,0,NOW()),
('c0000000-0000-0000-0000-000000000002','a0000000-0000-0000-0000-000000000001','https://images.unsplash.com/photo-1555921015-5532091f6026?auto=format&fit=crop&w=1200&q=80','Phố cổ Hội An lung linh hoa đăng về đêm',FALSE,1,NOW()),
('c0000000-0000-0000-0000-000000000003','a0000000-0000-0000-0000-000000000001','https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=1200&q=80','Bãi biển Mỹ Khê Đà Nẵng cát trắng mịn',FALSE,2,NOW()),
('c0000000-0000-0000-0000-000000000004','a0000000-0000-0000-0000-000000000002','https://images.unsplash.com/photo-1540555700478-4be289fbecef?auto=format&fit=crop&w=1200&q=80','Hoàng hôn lãng mạn tại Sunset Sanato Phú Quốc',TRUE,0,NOW()),
('c0000000-0000-0000-0000-000000000005','a0000000-0000-0000-0000-000000000002','https://images.unsplash.com/photo-1544551763-46a013bb70d5?auto=format&fit=crop&w=1200&q=80','Trải nghiệm lặn ngắm rạn san hô Hòn Mây Rút',FALSE,1,NOW()),
('c0000000-0000-0000-0000-000000000006','a0000000-0000-0000-0000-000000000002','https://images.unsplash.com/photo-1512100356356-de1b84283e18?auto=format&fit=crop&w=1200&q=80','Thiên đường vui chơi giải trí VinWonders',FALSE,2,NOW()),
('c0000000-0000-0000-0000-000000000007','a0000000-0000-0000-0000-000000000003','https://images.unsplash.com/photo-1528127269322-539801943592?auto=format&fit=crop&w=1200&q=80','Đèo Mã Pí Lèng - Hùng quan đệ nhất phương Bắc',TRUE,0,NOW()),
('c0000000-0000-0000-0000-000000000008','a0000000-0000-0000-0000-000000000003','https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=1200&q=80','Hẻm Tu Sản bên dòng sông Nho Quế xanh ngọc',FALSE,1,NOW()),
('c0000000-0000-0000-0000-000000000009','a0000000-0000-0000-0000-000000000003','https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?auto=format&fit=crop&w=1200&q=80','Cột cờ quốc gia Lũng Cú kiêu hãnh',FALSE,2,NOW())
ON CONFLICT (id) DO UPDATE SET image_url=EXCLUDED.image_url, caption=EXCLUDED.caption, is_primary=EXCLUDED.is_primary, display_order=EXCLUDED.display_order;

INSERT INTO tour_schedules (id, tour_id, departure_time, arrival_time, price_adult, price_child, total_seats, available_seats, version) VALUES
('e0000000-0000-0000-0000-000000000001','a0000000-0000-0000-0000-000000000001','2026-12-05 07:30:00+07','2026-12-07 18:00:00+07',4500000,3150000,25,25,0),
('e0000000-0000-0000-0000-000000000002','a0000000-0000-0000-0000-000000000001','2026-12-19 07:30:00+07','2026-12-21 18:00:00+07',4750000,3320000,30,30,0),
('e0000000-0000-0000-0000-000000000003','a0000000-0000-0000-0000-000000000002','2026-12-10 08:00:00+07','2026-12-13 17:00:00+07',6200000,4340000,20,20,0),
('e0000000-0000-0000-0000-000000000004','a0000000-0000-0000-0000-000000000003','2026-12-12 20:00:00+07','2026-12-15 22:00:00+07',3850000,2695000,16,16,0),
('e0000000-0000-0000-0000-000000000005','a0000000-0000-0000-0000-000000000004','2026-12-20 07:00:00+07','2026-12-22 19:00:00+07',4200000,2940000,30,30,0),
('e0000000-0000-0000-0000-000000000006','a0000000-0000-0000-0000-000000000005','2026-12-08 11:30:00+07','2026-12-09 12:00:00+07',3500000,2450000,20,20,0),
('e0000000-0000-0000-0000-000000000007','a0000000-0000-0000-0000-000000000006','2026-12-15 06:30:00+07','2026-12-17 19:00:00+07',3290000,2300000,25,25,0)
ON CONFLICT (id) DO UPDATE SET departure_time=EXCLUDED.departure_time, arrival_time=EXCLUDED.arrival_time, price_adult=EXCLUDED.price_adult, price_child=EXCLUDED.price_child, total_seats=EXCLUDED.total_seats, available_seats=EXCLUDED.available_seats;

COMMIT;
