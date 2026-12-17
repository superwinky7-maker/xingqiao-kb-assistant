<template>
  <div class="chat-page">
    <!-- 左侧会话列表 -->
    <div class="chat-sidebar">
      <el-button type="primary" class="new-btn" @click="newConversation">
        + 新建对话
      </el-button>

      <el-scrollbar class="conv-scroll">
        <div v-if="conversations.length === 0" class="conv-empty">
          暂无历史会话
        </div>
        <div
          v-for="c in conversations"
          :key="c.id"
          class="conv-item"
          :class="{ active: c.id === currentConversationId }"
          @click="selectConversation(c)"
        >
          <div class="conv-title">{{ c.title || '新对话' }}</div>
          <div class="conv-time">{{ formatTime(c.updatedAt || c.createdAt) }}</div>
          <span
            class="conv-delete"
            title="删除会话"
            @click.stop="handleDeleteConversation(c)"
          >
            ×
          </span>
        </div>
      </el-scrollbar>
    </div>

    <!-- 右侧聊天区 -->
    <div class="chat-main">
      <div class="chat-top">
        <div>
          <div class="chat-title">星桥科技制度问答</div>
          <div class="chat-sub">
            仅依据五份模拟制度回答，未覆盖事项会明确拒答
          </div>
        </div>
        <el-tag type="info" effect="plain">
          当前身份：{{ userStore.currentUserCode }}
        </el-tag>
      </div>

      <el-scrollbar ref="scrollRef" class="chat-body">
        <div v-if="messages.length === 0" class="welcome-box">
          <h3>你好，我可以帮你查询星桥科技模拟制度</h3>
          <p>可以试试下面这些问题：</p>
          <div class="quick-list">
            <el-button
              v-for="q in quickQuestions"
              :key="q"
              plain
              class="quick-btn"
              @click="sendQuery(q)"
            >
              {{ q }}
            </el-button>
          </div>
        </div>

        <div
          v-for="msg in messages"
          :key="msg.id || msg.content"
          class="message-row"
          :class="msg.role"
        >
          <div class="message-bubble">
            <div class="message-role">
              {{ msg.role === 'user' ? '我' : 'AI 助手' }}
            </div>
            <div class="message-content">{{ msg.content }}</div>

            <!-- 引用来源 -->
            <div
              v-if="msg.role === 'assistant' && msg.references && msg.references.length"
              class="ref-box"
            >
              <details>
                <summary>引用来源（{{ msg.references.length }}）</summary>
                <div
                  v-for="(ref, idx) in msg.references"
                  :key="idx"
                  class="ref-item"
                >
                  <div class="ref-head">
                    <span class="ref-doc">{{ ref.documentName || '未知文档' }}</span>
                    <span v-if="ref.score != null" class="ref-score">
                      相似度 {{ Number(ref.score).toFixed(2) }}
                    </span>
                  </div>
                  <div class="ref-content">{{ ref.content }}</div>
                </div>
              </details>
            </div>

            <!-- 反馈 -->
            <div
              v-if="msg.role === 'assistant' && typeof msg.id === 'number'"
              class="feedback-bar"
            >
              <el-button
                size="small"
                text
                :type="msg.feedback === 'like' ? 'success' : ''"
                :disabled="!!msg.feedback"
                @click="handleFeedback(msg, 'like')"
              >
                👍 有帮助
              </el-button>
              <el-button
                size="small"
                text
                :type="msg.feedback === 'dislike' ? 'danger' : ''"
                :disabled="!!msg.feedback"
                @click="handleFeedback(msg, 'dislike')"
              >
                👎 不准确
              </el-button>
              <span v-if="msg.feedback" class="feedback-done">已反馈</span>
            </div>
          </div>
        </div>

        <div v-if="sending" class="message-row assistant">
          <div class="message-bubble">
            <div class="message-role">AI 助手</div>
            <div class="message-content">正在检索制度并生成回答...</div>
          </div>
        </div>
      </el-scrollbar>

      <div class="chat-input-area">
        <el-input
          v-model="inputQuery"
          type="textarea"
          :rows="3"
          resize="none"
          placeholder="输入你的制度问题，Enter 发送，Shift+Enter 换行"
          @keydown="handleKeydown"
        />
        <el-button
          type="primary"
          class="send-btn"
          :loading="sending"
          :disabled="!inputQuery.trim()"
          @click="handleSend"
        >
          发送
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { nextTick, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../stores/user'
import {
  deleteConversation,
  getConversations,
  getMessages,
  sendChat,
  submitFeedback
} from '../api/chat'

const userStore = useUserStore()
const route = useRoute()

const conversations = ref([])
const currentConversationId = ref(null)
const messages = ref([])
const inputQuery = ref('')
const sending = ref(false)
const scrollRef = ref(null)

const quickQuestions = [
  '普通员工住宿标准每晚多少？超过350元怎么办？',
  'IT服务P1紧急的响应目标是什么？响应目标等于解决时限吗？',
  '公司年假具体有几天？',
  '连续2个工作日病假需要补充什么材料？',
  '公司食堂午餐补贴每天多少钱？'
]

function formatTime(val) {
  if (!val) return ''
  return String(val).replace('T', ' ').slice(0, 16)
}

function scrollToBottom() {
  nextTick(() => {
    const wrap = scrollRef.value?.wrapRef
    if (wrap) {
      wrap.scrollTop = wrap.scrollHeight
    }
  })
}

async function loadConversations() {
  try {
    const data = await getConversations(userStore.currentUserCode)
    conversations.value = Array.isArray(data) ? data : []
  } catch (e) {
    ElMessage.error(e.message || '加载会话列表失败')
  }
}

function newConversation() {
  currentConversationId.value = null
  messages.value = []
}

async function selectConversation(c) {
  currentConversationId.value = c.id
  try {
    const data = await getMessages(c.id)
    messages.value = (Array.isArray(data) ? data : []).map((m) => ({
      ...m,
      feedback: null
    }))
    scrollToBottom()
  } catch (e) {
    ElMessage.error(e.message || '加载历史消息失败')
  }
}

async function handleDeleteConversation(c) {
  try {
    await ElMessageBox.confirm(`确认删除会话“${c.title || '新对话'}”吗？`, '删除会话', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteConversation(c.id)
    if (currentConversationId.value === c.id) {
      newConversation()
    }
    await loadConversations()
    ElMessage.success('会话已删除')
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') {
      ElMessage.error(e.message || '删除失败')
    }
  }
}

async function sendQuery(text) {
  const q = (text || '').trim()
  if (!q || sending.value) return

  inputQuery.value = ''
  sending.value = true

  messages.value.push({
    id: 'temp-' + Date.now(),
    role: 'user',
    content: q,
    references: []
  })
  scrollToBottom()

  try {
    const res = await sendChat({
      conversationId: currentConversationId.value,
      userCode: userStore.currentUserCode,
      query: q
    })

    currentConversationId.value = res.conversationId
    messages.value.push({
      id: res.messageId,
      role: 'assistant',
      content: res.answer,
      references: res.references || [],
      feedback: null
    })

    await loadConversations()
  } catch (e) {
    ElMessage.error(e.message || '发送失败，请确认后端服务已启动')
  } finally {
    sending.value = false
    scrollToBottom()
  }
}

function handleSend() {
  sendQuery(inputQuery.value)
}

function handleKeydown(e) {
  if (e.key === 'Enter' && !e.shiftKey && !e.isComposing) {
    e.preventDefault()
    handleSend()
  }
}

async function handleFeedback(msg, rating) {
  if (msg.feedback) return

  try {
    let reason = ''
    if (rating === 'dislike') {
      const result = await ElMessageBox.prompt('请填写点踩原因（可选）', '回答反馈', {
        confirmButtonText: '提交',
        cancelButtonText: '取消',
        inputPlaceholder: '例如：回答不准确、引用不对、未拒答等'
      })
      reason = result.value || ''
    }

    await submitFeedback(msg.id, { rating, reason })
    msg.feedback = rating
    ElMessage.success('感谢反馈')
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') {
      ElMessage.error(e.message || '反馈提交失败')
    }
  }
}

watch(
  () => userStore.currentUserCode,
  async () => {
    newConversation()
    await loadConversations()
  }
)

onMounted(async () => {
  await loadConversations()

  const q = route.query.q
  if (typeof q === 'string' && q.trim()) {
    await sendQuery(q)
    window.history.replaceState({}, '', '/chat')
  }
})
</script>

<style scoped>
.chat-page {
  display: flex;
  gap: 16px;
  height: calc(100vh - 100px);
}

.chat-sidebar {
  width: 260px;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  padding: 12px;
  display: flex;
  flex-direction: column;
}

.new-btn {
  width: 100%;
  margin-bottom: 10px;
}

.conv-scroll {
  flex: 1;
}

.conv-empty {
  color: #909399;
  font-size: 13px;
  text-align: center;
  padding: 20px 0;
}

.conv-item {
  position: relative;
  padding: 10px 26px 10px 10px;
  border-radius: 6px;
  cursor: pointer;
  margin-bottom: 6px;
  background: #f5f7fa;
}

.conv-item:hover {
  background: #ecf5ff;
}

.conv-item.active {
  background: #d9ecff;
}

.conv-title {
  font-size: 14px;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.conv-time {
  margin-top: 4px;
  font-size: 12px;
  color: #909399;
}

.conv-delete {
  position: absolute;
  right: 8px;
  top: 8px;
  color: #909399;
  font-size: 16px;
  display: none;
}

.conv-item:hover .conv-delete {
  display: inline;
}

.chat-main {
  flex: 1;
  min-width: 0;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  display: flex;
  flex-direction: column;
}

.chat-top {
  height: 62px;
  padding: 0 16px;
  border-bottom: 1px solid #ebeef5;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.chat-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.chat-sub {
  margin-top: 2px;
  font-size: 12px;
  color: #909399;
}

.chat-body {
  flex: 1;
  padding: 16px;
  background: #f8fafc;
}

.welcome-box {
  max-width: 760px;
  margin: 40px auto;
  text-align: center;
}

.welcome-box h3 {
  margin-bottom: 8px;
  color: #303133;
}

.welcome-box p {
  color: #606266;
  margin-bottom: 16px;
}

.quick-list {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 10px;
}

.quick-btn {
  margin: 0;
}

.message-row {
  display: flex;
  margin-bottom: 14px;
}

.message-row.user {
  justify-content: flex-end;
}

.message-row.assistant {
  justify-content: flex-start;
}

.message-bubble {
  max-width: 78%;
  padding: 10px 14px;
  border-radius: 8px;
  background: #fff;
  border: 1px solid #e4e7ed;
}

.message-row.user .message-bubble {
  background: #409eff;
  color: #fff;
  border-color: #409eff;
}

.message-role {
  font-size: 12px;
  opacity: 0.75;
  margin-bottom: 6px;
}

.message-content {
  font-size: 14px;
  line-height: 1.7;
  white-space: pre-wrap;
  word-break: break-word;
}

.ref-box {
  margin-top: 10px;
  border-top: 1px dashed #dcdfe6;
  padding-top: 8px;
}

.ref-box summary {
  cursor: pointer;
  font-size: 12px;
  color: #409eff;
  user-select: none;
}

.ref-item {
  margin-top: 8px;
  padding: 8px;
  background: #f5f7fa;
  border-radius: 4px;
}

.ref-head {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  font-size: 12px;
  color: #606266;
}

.ref-doc {
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.ref-score {
  flex-shrink: 0;
  color: #909399;
}

.ref-content {
  margin-top: 4px;
  font-size: 12px;
  color: #606266;
  line-height: 1.5;
  white-space: pre-wrap;
}

.feedback-bar {
  margin-top: 8px;
  border-top: 1px dashed #ebeef5;
  padding-top: 6px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.feedback-done {
  font-size: 12px;
  color: #67c23a;
}

.chat-input-area {
  border-top: 1px solid #ebeef5;
  padding: 12px;
  display: flex;
  gap: 10px;
  align-items: flex-end;
}

.send-btn {
  height: 76px;
  width: 84px;
  flex-shrink: 0;
}
</style>