import os

dict_replace = {
    "Táº¥t cáº£": "Tất cả",
    "ChÆ°a thanh toÃ¡n": "Chưa thanh toán",
    "Ä Ã£ thanh toÃ¡n": "Đã thanh toán",
    "Ä Ã£ nháº­n phÃ²ng": "Đã nhận phòng",
    "Chá»  nháº­n phÃ²ng": "Chờ nhận phòng",
    "Ä Ã£ tráº£ phÃ²ng": "Đã trả phòng",
    "Ä Ã£ há»§y": "Đã hủy",
    "KhÃ¡ch hÃ ng": "Khách hàng",
    "khÃ¡ch hÃ ng": "khách hàng",
    "Dá»‹ch vá»¥": "Dịch vụ",
    "dá»‹ch vá»¥": "dịch vụ",
    "Báº£o trÃ¬": "Bảo trì",
    "PhÃ²ng trá»‘ng": "Phòng trống",
    "PhÃ²ng Ä‘Ã£ Ä‘áº·t": "Phòng đã đặt",
    "PhÃ²ng Ä‘ang thuÃª": "Phòng đang thuê",
    "Loáº¡i phÃ²ng": "Loại phòng",
    "GiÃ¡": "Giá",
    "Tráº¡ng thÃ¡i": "Trạng thái",
    "Thanh toÃ¡n": "Thanh toán",
    "In hÃ³a Ä‘Æ¡n": "In hóa đơn",
    "Chi tiáº¿t": "Chi tiết",
    "LÆ°u": "Lưu",
    "ThÃªm": "Thêm",
    "Cáº­p nháº­t": "Cập nhật",
    "XÃ³a": "Xóa",
    "Khuyáº¿n mÃ£i": "Khuyến mãi",
    "MÃ£": "Mã",
    "Sá»‘ Ä‘iá»‡n thoáº¡i": "Số điện thoại",
    "Sá»‘ lÆ°á»£ng": "Số lượng",
    "Tá»•ng tiá» n": "Tổng tiền",
    "ThÃ nh tiá» n": "Thành tiền",
    "Tiá» n thá»«a": "Tiền thừa",
    "NgÃ y láº­p": "Ngày lập",
    "NgÃ y nháº­n": "Ngày nhận",
    "NgÃ y tráº£": "Ngày trả",
    "Ä á»“ng": "Đồng",
    "Biá»ƒu Ä‘á»“": "Biểu đồ",
    "Doanh thu": "Doanh thu",
    "BÃ¡o cÃ¡o": "Báo cáo",
    "Thá»‘ng kÃª": "Thống kê",
    "MÃ n hÃ¬nh": "Màn hình",
    "Quáº£n lÃ½": "Quản lý",
    "HÆ°á»›ng dáº«n": "Hướng dẫn",
    "Dá»¯ liá»‡u": "Dữ liệu",
    "ChÆ°a": "Chưa",
    "Ä Ã£": "Đã",
    "HÃºt thuá»‘c": "Hút thuốc",
    "Táº§ng": "Tầng",
    "TÃ¬m kiáº¿m": "Tìm kiếm",
    "Triá»ƒn khai": "Triển khai",
    "khÃ´ng": "không",
    "Tháº¥t báº¡i": "Thất bại",
    "ThÃ nh cÃ´ng": "Thành công",
    "Ä á»“ng Ã½": "Đồng ý",
    "XÃ¡c nháº­n": "Xác nhận",
    "Sá»‘": "Số",
    "Ä‘iá»‡n thoáº¡i": "điện thoại",
    "giá»›i tÃ­nh": "giới tính",
    "GiÆ°á» ng": "Giường",
    "Ä‘Ã³ng": "đóng",
    "má»Ÿ": "mở",
    "vÃ ": "và",
    "cá»§a": "của",
    "Lá»—i": "Lỗi",
    "HÃ³a Ä Æ¡n": "Hóa Đơn",
    "Phiáº¿u Ä áº·t": "Phiếu Đặt",
    "KhÃ¡ch HÃ ng": "Khách Hàng",
    "Ä ã nhận phòng": "Đã nhận phòng",
    "Chá»  nhận phòng": "Chờ nhận phòng",
    "Ä ã trả phòng": "Đã trả phòng",
    "Ä ã há»§y": "Đã hủy",
    "Trá»£ lÃ½": "Trợ lý",
    "áº£o": "ảo",
    "thÃ´ng minh": "thông minh",
    "Thiáº¿t káº¿": "Thiết kế",
    "giao diá»‡n": "giao diện",
    "hiá»‡n Ä‘áº¡i": "hiện đại",
    "há»— trá»£": "hỗ trợ",
    "truy váº¥n": "truy vấn",
    "dá»¯ liá»‡u": "dữ liệu",
    "thá» i gian thá»±c": "thời gian thực",
    "Ä ã thanh toán": "Đã thanh toán"
}

import fnmatch

fixed_count = 0
for root, dirnames, filenames in os.walk('src/main/java'):
    for filename in fnmatch.filter(filenames, '*.java'):
        file_path = os.path.join(root, filename)
        try:
            with open(file_path, 'r', encoding='utf-8') as f:
                content = f.read()
            
            changed = False
            for k, v in dict_replace.items():
                if k in content:
                    content = content.replace(k, v)
                    changed = True
            
            if changed:
                with open(file_path, 'w', encoding='utf-8') as f:
                    f.write(content)
                print(f"Fixed: {file_path}")
                fixed_count += 1
        except Exception as e:
            pass

print(f"DONE. Fixed {fixed_count} files.")
