package com.rbdip.bookstore.review;

/**
 * Контракт модуля review на проверку истории покупок (Strangler Fig вместо прямого
 * доступа к пакету order).
 */
public interface PurchaseHistoryAccess {

    boolean hasRecordedPurchases();
}