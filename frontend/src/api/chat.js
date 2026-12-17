import http from './http'

export function sendChat(payload) {
  return http.post('/chat', payload)
}

export function getConversations(userCode) {
  return http.get('/conversations', { params: { userCode } })
}

export function getMessages(conversationId) {
  return http.get(`/conversations/${conversationId}/messages`)
}

export function deleteConversation(conversationId) {
  return http.delete(`/conversations/${conversationId}`)
}

export function submitFeedback(messageId, payload) {
  return http.post(`/messages/${messageId}/feedback`, payload)
}