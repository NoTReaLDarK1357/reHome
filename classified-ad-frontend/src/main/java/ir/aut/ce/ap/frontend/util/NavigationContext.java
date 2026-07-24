package ir.aut.ce.ap.frontend.util;

public class NavigationContext {

    private static Long selectedAdId;
    private static Long selectedConversationId;
    private static Long selectedSellerId;

    public static void setSelectedAdId(Long adId) {
        selectedAdId = adId;
    }

    public static Long getSelectedAdId() {
        return selectedAdId;
    }

    public static void setSelectedConversationId(Long conversationId) {
        selectedConversationId = conversationId;
    }

    public static Long getSelectedConversationId() {
        return selectedConversationId;
    }

    public static void setSelectedSellerId(Long sellerId) {
        selectedSellerId = sellerId;
    }

    public static Long getSelectedSellerId() {
        return selectedSellerId;
    }
}