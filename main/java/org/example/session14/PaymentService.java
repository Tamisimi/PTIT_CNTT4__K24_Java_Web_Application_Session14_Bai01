package org.example.session14;

import org.example.session14.model.Order;
import org.example.session14.model.Wallet;
import org.example.session14.config.HibernateUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class PaymentService {

    public void processPayment(Long orderId, Long walletId, double totalAmount) {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction transaction = null;

        try {
            // BẮT ĐẦU TRANSACTION: Đánh dấu điểm bắt đầu của một đơn vị công việc nguyên tử
            transaction = session.beginTransaction();

            // 1. Cập nhật trạng thái đơn hàng
            Order order = session.get(Order.class, orderId);
            if (order == null) throw new RuntimeException("Không tìm thấy đơn hàng!");

            order.setStatus("PAID");
            session.update(order); // Thay đổi này mới chỉ nằm ở bộ nhớ đệm (Persistence Context)

            // GIẢ LẬP LỖI: Mất kết nối đến Service Ví
            if (true) {
                throw new RuntimeException("Kết nối đến cổng thanh toán thất bại!");
            }

            // 2. Trừ tiền trong ví khách hàng
            Wallet wallet = session.get(Wallet.class, walletId);
            if (wallet == null) throw new RuntimeException("Không tìm thấy ví!");

            if (wallet.getBalance() < totalAmount) {
                throw new RuntimeException("Số dư không đủ!");
            }

            wallet.setBalance(wallet.getBalance() - totalAmount);
            session.update(wallet);

            // XÁC NHẬN (COMMIT): Nếu mọi thứ thành công, đẩy toàn bộ thay đổi xuống DB một lần duy nhất
            transaction.commit();
            System.out.println("Thanh toán hoàn tất!");

        } catch (Exception e) {
            // HOÀN TÁC (ROLLBACK): Nếu có bất kỳ lỗi nào, hủy bỏ mọi thay đổi trong Transaction này
            if (transaction != null) {
                transaction.rollback();
            }
            System.out.println("Lỗi hệ thống: " + e.getMessage());
            System.out.println("Dữ liệu đã được khôi phục (Rollback). Đơn hàng chưa bị đổi trạng thái.");
        } finally {
            session.close();
        }
    }
}