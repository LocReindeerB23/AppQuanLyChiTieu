package com.example.apptaichinh.firebase;

import android.util.Log;

import com.example.apptaichinh.model.Budget;
import com.example.apptaichinh.model.Category;
import com.example.apptaichinh.model.Transaction;
import com.example.apptaichinh.model.User;
import com.example.apptaichinh.utils.Constants;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class FirebaseStoreManager {
    private static final String TAG = "FirebaseManager";
    private static FirebaseStoreManager instance;
    private final FirebaseFirestore db;

    // Singleton Pattern: Để gọi ở đâu cũng được
    private FirebaseStoreManager() {
        db = FirebaseFirestore.getInstance();
    }

    public static synchronized FirebaseStoreManager getInstance() {
        if (instance == null) {
            instance = new FirebaseStoreManager();
        }
        return instance;
    }

    // ================== PHẦN 1: USER (NGƯỜI DÙNG) ==================

    /** Lưu thông tin user mới khi Đăng ký */
    public void addUser(User user, FirestoreCallback<Void> callback) {
        db.collection(Constants.COLLECTION_USERS)
                .document(user.getUserId()) // Dùng ID của Auth làm ID document luôn
                .set(user)
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    /** Lấy thông tin chi tiết User từ Firestore */
    public void getUser(String userId, FirestoreCallback<User> callback) {
        db.collection(Constants.COLLECTION_USERS).document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        User user = documentSnapshot.toObject(User.class);
                        callback.onSuccess(user);
                    } else {
                        callback.onFailure(new Exception("User không tồn tại"));
                    }
                })
                .addOnFailureListener(callback::onFailure);
    }

    /** Cập nhật thông tin User (Tên, SĐT) */
    public void updateUser(User user, FirestoreCallback<Void> callback) {
        db.collection(Constants.COLLECTION_USERS).document(user.getUserId())
                .set(user) // Ghi đè thông tin mới
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }
    // ================== PHẦN 2: TRANSACTION (GIAO DỊCH) ==================

    /** Thêm giao dịch mới */
    public void addTransaction(Transaction transaction, FirestoreCallback<Void> callback) {
        // Tạo document rỗng để lấy ID trước
        DocumentReference docRef = db.collection(Constants.COLLECTION_TRANSACTIONS).document();
        transaction.setTransactionId(docRef.getId()); // Gán ID đó vào object

        docRef.set(transaction)
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    /** Lấy danh sách giao dịch CỦA RIÊNG USER ĐÓ */
    public void getTransactionsByUser(String userId, FirestoreCallback<List<Transaction>> callback) {
        db.collection(Constants.COLLECTION_TRANSACTIONS)
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Transaction> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        list.add(doc.toObject(Transaction.class));
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onFailure);
    }

    /** Xóa giao dịch */
    public void deleteTransaction(String transactionId, FirestoreCallback<Void> callback) {
        db.collection(Constants.COLLECTION_TRANSACTIONS).document(transactionId)
                .delete()
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    /** Cập nhật giao dịch (Sửa) */
    public void updateTransaction(Transaction transaction, FirestoreCallback<Void> callback) {
        db.collection(Constants.COLLECTION_TRANSACTIONS).document(transaction.getTransactionId())
                .set(transaction)
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    // ================== PHẦN 3: CATEGORY (DANH MỤC) ==================

    /** Thêm danh mục */
    public void addCategory(Category category, FirestoreCallback<Void> callback) {
        DocumentReference docRef = db.collection(Constants.COLLECTION_CATEGORIES).document();
        category.setCategoryId(docRef.getId());

        docRef.set(category)
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    /** Cập nhật danh mục */
    public void updateCategory(Category category, FirestoreCallback<Void> callback) {
        db.collection(Constants.COLLECTION_CATEGORIES).document(category.getCategoryId())
                .set(category)
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    /** Xóa danh mục */
    public void deleteCategory(String categoryId, FirestoreCallback<Void> callback) {
        db.collection(Constants.COLLECTION_CATEGORIES).document(categoryId)
                .delete()
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    /** Lấy danh mục của User */
    public void getCategoriesByUser(String userId, FirestoreCallback<List<Category>> callback) {
        db.collection(Constants.COLLECTION_CATEGORIES)
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Category> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        list.add(doc.toObject(Category.class));
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onFailure);
    }

    // ================== PHẦN 4: BUDGET (NGÂN SÁCH) ==================

    /** Thêm ngân sách */
    public void addBudget(Budget budget, FirestoreCallback<Void> callback) {
        DocumentReference docRef = db.collection(Constants.COLLECTION_BUDGETS).document();
        budget.setBudgetId(docRef.getId());

        docRef.set(budget)
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    /** Cập nhật ngân sách */
    public void updateBudget(Budget budget, FirestoreCallback<Void> callback) {
        db.collection(Constants.COLLECTION_BUDGETS).document(budget.getBudgetId())
                .set(budget)
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    /** Xóa ngân sách */
    public void deleteBudget(String budgetId, FirestoreCallback<Void> callback) {
        db.collection(Constants.COLLECTION_BUDGETS).document(budgetId)
                .delete()
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    /** Lấy danh sách ngân sách của User */
    public void getBudgetsByUser(String userId, FirestoreCallback<List<Budget>> callback) {
        db.collection(Constants.COLLECTION_BUDGETS)
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Budget> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        list.add(doc.toObject(Budget.class));
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onFailure);
    }

    /** Cập nhật số tiền đã chi tiêu trong Ngân sách */
    public void updateBudgetSpent(String budgetId, double newSpentAmount) {
        db.collection(Constants.COLLECTION_BUDGETS).document(budgetId)
                .update("currentSpent", newSpentAmount)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Cập nhật ngân sách thành công"))
                .addOnFailureListener(e -> Log.e(TAG, "Lỗi cập nhật ngân sách", e));
    }

    // ================== PHẦN 5: EXPORT HISTORY (LỊCH SỬ XUẤT) ==================

    public void addExportHistory(com.example.apptaichinh.model.ExportHistory history, FirestoreCallback<Void> callback) {
        DocumentReference docRef = db.collection("export_history").document();
        docRef.set(history)
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    // ================== INTERFACE CALLBACK ==================
    public interface FirestoreCallback<T> {
        void onSuccess(T result);
        void onFailure(Exception e);
    }
}