package com.mycompany.scrollio.system.Message;

import com.mycompany.scrollio.system.Message.MessageDAO;
import com.mycompany.scrollio.system.User.UserDAO;
import com.mycompany.scrollio.system.Message.Message;
import com.mycompany.scrollio.system.User.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class MessageService {
    private static final Logger logger = LoggerFactory.getLogger(MessageService.class);
    private final MessageDAO messageDAO;
    private final UserDAO userDAO;

    public MessageService() {
        this.messageDAO = new MessageDAO();
        this.userDAO = new UserDAO();
    }

    // Send message
    public Long sendMessage(Long senderId, Long receiverId, String messageText, String messageType) throws SQLException {
        // Validate inputs
        if (senderId == null) {
            throw new IllegalArgumentException("Sender ID cannot be null");
        }
        if (receiverId == null) {
            throw new IllegalArgumentException("Receiver ID cannot be null");
        }
        if (messageText == null || messageText.trim().isEmpty()) {
            throw new IllegalArgumentException("Message text cannot be empty");
        }

        // Check if users exist
        User sender = userDAO.getUserById(senderId);
        if (sender == null) {
            throw new IllegalArgumentException("Sender not found with ID: " + senderId);
        }

        User receiver = userDAO.getUserById(receiverId);
        if (receiver == null) {
            throw new IllegalArgumentException("Receiver not found with ID: " + receiverId);
        }

        // Don't allow sending message to yourself
        if (senderId.equals(receiverId)) {
            throw new IllegalArgumentException("Cannot send message to yourself");
        }

        // Validate message type
        if (messageType != null && !isValidMessageType(messageType)) {
            throw new IllegalArgumentException("Invalid message type: " + messageType);
        }

        // Create message
        Message message = new Message();
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setMessageText(messageText.trim());
        message.setMessageType(messageType != null ? messageType.toUpperCase() : "TEXT");
        message.setIsRead(false);

        Long messageId = messageDAO.createMessage(message);
        logger.info("Sent message ID: {} from user: {} to user: {}", messageId, senderId, receiverId);
        return messageId;
    }

    // Get message by ID
    public Message getMessageById(Long id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("Message ID cannot be null");
        }

        Message message = messageDAO.getMessageById(id);
        if (message == null) {
            logger.warn("Message not found with ID: {}", id);
        }
        return message;
    }

    // Get conversation between two users
    public List<Message> getConversation(Long userId1, Long userId2, int limit, int offset) throws SQLException {
        if (userId1 == null || userId2 == null) {
            throw new IllegalArgumentException("User IDs cannot be null");
        }

        if (limit <= 0) limit = 50;
        if (offset < 0) offset = 0;

        return messageDAO.getConversation(userId1, userId2, limit, offset);
    }

    // Get user's conversations (inbox)
    public List<Message> getUserConversations(Long userId, int limit, int offset) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        return messageDAO.getUserConversations(userId, limit, offset);
    }

    // Mark message as read
    public boolean markMessageAsRead(Long messageId) throws SQLException {
        if (messageId == null) {
            throw new IllegalArgumentException("Message ID cannot be null");
        }

        boolean marked = messageDAO.markMessageAsRead(messageId);
        if (marked) {
            logger.info("Marked message as read: {}", messageId);
        }
        return marked;
    }

    // Mark conversation as read
    public boolean markConversationAsRead(Long userId1, Long userId2) throws SQLException {
        if (userId1 == null || userId2 == null) {
            throw new IllegalArgumentException("User IDs cannot be null");
        }

        boolean marked = messageDAO.markConversationAsRead(userId1, userId2);
        if (marked) {
            logger.info("Marked conversation as read between users: {} and {}", userId1, userId2);
        }
        return marked;
    }

    // Get unread message count for user
    public int getUnreadMessageCount(Long userId) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        return messageDAO.getUnreadMessageCount(userId);
    }

    // Delete message
    public boolean deleteMessage(Long messageId, Long userId) throws SQLException {
        if (messageId == null) {
            throw new IllegalArgumentException("Message ID cannot be null");
        }
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        boolean deleted = messageDAO.deleteMessage(messageId, userId);
        if (deleted) {
            logger.info("Deleted message: {} by user: {}", messageId, userId);
        }
        return deleted;
    }

    // Get recent messages for user
    public List<Message> getRecentMessages(Long userId, int limit) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (limit <= 0) limit = 10;

        return messageDAO.getRecentMessages(userId, limit);
    }

    // Send system message
    public Long sendSystemMessage(Long receiverId, String messageText) throws SQLException {
        if (receiverId == null) {
            throw new IllegalArgumentException("Receiver ID cannot be null");
        }
        if (messageText == null || messageText.trim().isEmpty()) {
            throw new IllegalArgumentException("Message text cannot be empty");
        }

        // System messages use a special sender ID (0 or -1)
        Long systemSenderId = -1L;

        return sendMessage(systemSenderId, receiverId, messageText, "SYSTEM");
    }

    // Get conversation participants
    public List<User> getConversationParticipants(Long userId) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        // Get recent conversations to find participants
        List<Message> conversations = messageDAO.getUserConversations(userId, Integer.MAX_VALUE, 0);
        
        // Extract unique participant IDs
        java.util.Set<Long> participantIds = new java.util.HashSet<>();
        for (Message conversation : conversations) {
            if (conversation.getSenderId().equals(userId)) {
                participantIds.add(conversation.getReceiverId());
            } else {
                participantIds.add(conversation.getSenderId());
            }
        }

        // Get user details for participants
        List<User> participants = new java.util.ArrayList<>();
        for (Long participantId : participantIds) {
            User participant = userDAO.getUserById(participantId);
            if (participant != null) {
                participants.add(participant);
            }
        }

        return participants;
    }

    // Get conversation summary
    public Map<String, Object> getConversationSummary(Long userId1, Long userId2) throws SQLException {
        if (userId1 == null || userId2 == null) {
            throw new IllegalArgumentException("User IDs cannot be null");
        }

        Map<String, Object> summary = new HashMap<>();
        
        // Get recent messages
        List<Message> messages = getConversation(userId1, userId2, 1, 0);
        if (!messages.isEmpty()) {
            Message lastMessage = messages.get(0);
            summary.put("last_message", lastMessage.getMessageText());
            summary.put("last_message_time", lastMessage.getCreatedAt());
            summary.put("last_sender_id", lastMessage.getSenderId());
        }

        // Get unread count
        int unreadCount = 0;
        List<Message> allMessages = getConversation(userId1, userId2, Integer.MAX_VALUE, 0);
        for (Message message : allMessages) {
            if (message.getReceiverId().equals(userId1) && !message.getIsRead()) {
                unreadCount++;
            }
        }
        summary.put("unread_count", unreadCount);

        return summary;
    }

    // Get messaging statistics
    public Map<String, Object> getMessagingStatistics(Long userId) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        Map<String, Object> stats = new HashMap<>();
        
        stats.put("total_conversations", getUserConversations(userId, Integer.MAX_VALUE, 0).size());
        stats.put("unread_messages", getUnreadMessageCount(userId));
        stats.put("total_messages", messageDAO.getRecentMessages(userId, Integer.MAX_VALUE).size());

        return stats;
    }

    // Validate message type
    private boolean isValidMessageType(String messageType) {
        if (messageType == null) return false;
        
        String[] validTypes = {
            "TEXT",
            "IMAGE",
            "VIDEO",
            "AUDIO",
            "SYSTEM"
        };
        
        for (String validType : validTypes) {
            if (validType.equalsIgnoreCase(messageType)) {
                return true;
            }
        }
        return false;
    }

    // Check if users can message each other
    public boolean canMessageUser(Long senderId, Long receiverId) throws SQLException {
        if (senderId == null || receiverId == null) {
            return false;
        }

        // Check if users exist
        User sender = userDAO.getUserById(senderId);
        User receiver = userDAO.getUserById(receiverId);
        
        if (sender == null || receiver == null) {
            return false;
        }

        // Check if receiver allows messages from non-followers
        // This could be extended with privacy settings
        return true;
    }

    // Get message preview for conversation list
    public String getMessagePreview(String messageText, int maxLength) {
        if (messageText == null) return "";
        
        if (messageText.length() <= maxLength) {
            return messageText;
        }
        
        return messageText.substring(0, maxLength) + "...";
    }

    public List<Message> getMessagesForUser(Long userId, int limit, int offset) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getMessagesForUser'");
    }

    public Long sendMessage(Message message) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'sendMessage'");
    }

    public boolean deleteMessage(Long id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'deleteMessage'");
    }
} 