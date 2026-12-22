package com.bookhub.service;

import com.bookhub.dao.UserDAO;
import com.bookhub.model.User;
import com.bookhub.model.enums.UserRole;
import com.bookhub.util.PasswordUtil;

import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.regex.Pattern;

public class UserService {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_.-]{3,50}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9+()\\s-]{8,20}$");

    public User registerCustomer(String username,
                                 String rawPassword,
                                 String confirmPassword,
                                 String fullName,
                                 String email,
                                 String phone) {
        String cleanFullName = requireNonBlank(fullName, "Họ và tên không được để trống.");
        if (cleanFullName.length() > 100) {
            throw new IllegalArgumentException("Họ và tên không được vượt quá 100 ký tự.");
        }

        String cleanEmail = requireNonBlank(email, "Email không được để trống.").toLowerCase();
        if (cleanEmail.length() > 100 || !EMAIL_PATTERN.matcher(cleanEmail).matches()) {
            throw new IllegalArgumentException("Định dạng email không hợp lệ.");
        }

        String cleanUsername;
        if (username == null || username.trim().isEmpty()) {
            cleanUsername = deriveUsernameFromEmail(cleanEmail);
        } else {
            cleanUsername = username.trim();
        }
        if (!USERNAME_PATTERN.matcher(cleanUsername).matches()) {
            throw new IllegalArgumentException("Tên đăng nhập phải từ 3–50 ký tự và chỉ gồm chữ cái, số, dấu chấm, gạch ngang hoặc gạch dưới.");
        }

        String cleanPhone = normalizeOptionalPhone(phone);

        PasswordUtil.checkPasswordStrength(rawPassword);
        if (confirmPassword == null || !rawPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("Mật khẩu xác nhận không khớp.");
        }

        if (UserDAO.usernameExists(cleanUsername)) {
            throw new IllegalArgumentException("Tên đăng nhập đã tồn tại. Vui lòng chọn tên khác.");
        }
        if (UserDAO.emailExists(cleanEmail)) {
            throw new IllegalArgumentException("Email này đã được đăng ký tài khoản.");
        }

        String passwordHash;
        try {
            passwordHash = PasswordUtil.hashAndSaltPassword(rawPassword);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Không thể mã hóa mật khẩu.", e);
        }

        User newUser = new User(
                cleanUsername,
                passwordHash,
                cleanFullName,
                cleanEmail,
                cleanPhone,
                UserRole.CUSTOMER
        );
        UserDAO.insert(newUser);
        return newUser;
    }

    public User authenticate(String identifier, String rawPassword) {
        if (identifier == null || identifier.trim().isEmpty()
                || rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ email/tên đăng nhập và mật khẩu.");
        }

        User user = UserDAO.selectByUsernameOrEmail(identifier.trim());
        if (user == null || !PasswordUtil.verifyPassword(rawPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Thông tin đăng nhập hoặc mật khẩu không chính xác.");
        }
        return user;
    }

    public User updateCustomerProfile(int userId, String fullName, String email, String phone) {
        User existing = UserDAO.selectById(userId);
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy tài khoản người dùng.");
        }

        String cleanFullName = requireNonBlank(fullName, "Họ và tên không được để trống.");
        if (cleanFullName.length() > 100) {
            throw new IllegalArgumentException("Họ và tên không được vượt quá 100 ký tự.");
        }

        String cleanEmail = requireNonBlank(email, "Email không được để trống.").toLowerCase();
        if (cleanEmail.length() > 100 || !EMAIL_PATTERN.matcher(cleanEmail).matches()) {
            throw new IllegalArgumentException("Định dạng email không hợp lệ.");
        }

        if (UserDAO.emailExistsForOtherUser(cleanEmail, userId)) {
            throw new IllegalArgumentException("Email này đã thuộc về một tài khoản khác.");
        }

        String cleanPhone = normalizeOptionalPhone(phone);

        existing.updateProfile(cleanFullName, cleanEmail, cleanPhone);
        UserDAO.update(existing);
        return existing;
    }

    public void changePassword(int userId,
                               String currentPassword,
                               String newPassword,
                               String confirmPassword) {
        User existing = UserDAO.selectById(userId);
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy tài khoản người dùng.");
        }
        if (currentPassword == null || !PasswordUtil.verifyPassword(currentPassword, existing.getPasswordHash())) {
            throw new IllegalArgumentException("Mật khẩu hiện tại không chính xác.");
        }
        PasswordUtil.checkPasswordStrength(newPassword);
        if (confirmPassword == null || !newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("Mật khẩu mới và xác nhận mật khẩu không khớp.");
        }

        try {
            existing.setPasswordHash(PasswordUtil.hashAndSaltPassword(newPassword));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Không thể mã hóa mật khẩu mới.", e);
        }
        UserDAO.update(existing);
    }

    public List<User> getCustomers(String keyword) {
        return UserDAO.searchCustomers(keyword);
    }

    public User getCustomerById(int userId) {
        User user = UserDAO.selectById(userId);
        if (user == null || user.getRole() != UserRole.CUSTOMER) {
            return null;
        }
        return user;
    }

    public User getUserById(int userId) {
        return UserDAO.selectById(userId);
    }

    private String requireNonBlank(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    private String normalizeOptionalPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return null;
        }
        String cleaned = phone.trim();
        if (!PHONE_PATTERN.matcher(cleaned).matches()) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ (8–20 chữ số).");
        }
        return cleaned;
    }

    private String deriveUsernameFromEmail(String email) {
        int atIndex = email.indexOf('@');
        String base = (atIndex > 0 ? email.substring(0, atIndex) : email)
                .replaceAll("[^a-zA-Z0-9_.-]", "_");
        if (base.length() < 3) {
            base = base + "_user";
        }
        if (base.length() > 44) {
            base = base.substring(0, 44);
        }
        String candidate = base;
        int suffix = 1;
        while (UserDAO.usernameExists(candidate)) {
            candidate = base + suffix;
            suffix++;
        }
        return candidate;
    }
}
