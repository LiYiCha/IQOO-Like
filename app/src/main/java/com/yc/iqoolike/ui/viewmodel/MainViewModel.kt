package com.yc.iqoolike.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yc.iqoolike.IQOOApplication
import com.yc.iqoolike.data.Constants
import com.yc.iqoolike.data.LogEntry
import com.yc.iqoolike.data.SecurityUtil
import com.yc.iqoolike.data.TokenModel
import com.yc.iqoolike.data.TokenRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val repository: TokenRepository = IQOOApplication.instance.repository

    val latestToken: StateFlow<TokenModel?> = repository.latestToken
    val historyList: StateFlow<List<TokenModel>> = repository.historyList
    val logs: StateFlow<List<LogEntry>> = repository.logs
    val isBypassSignatureEnabled: StateFlow<Boolean> = repository.isBypassSignatureEnabled

    val isModuleActive: StateFlow<Boolean> = repository.isModuleActive
    val targetPid: StateFlow<Int> = repository.targetPid

    private val _isTargetInstalled = MutableStateFlow(false)
    val isTargetInstalled: StateFlow<Boolean> = _isTargetInstalled.asStateFlow()

    private val _isTargetRunning = MutableStateFlow(false)
    val isTargetRunning: StateFlow<Boolean> = _isTargetRunning.asStateFlow()

    private val _isFetching = MutableStateFlow(false)
    val isFetching: StateFlow<Boolean> = _isFetching.asStateFlow()

    private val _fetchElapsedSeconds = MutableStateFlow(0)
    val fetchElapsedSeconds: StateFlow<Int> = _fetchElapsedSeconds.asStateFlow()

    private val _statusMessage = MutableStateFlow("")
    val statusMessage: StateFlow<String> = _statusMessage.asStateFlow()

    private var currentNonce: String = ""
    private var ignoredTokenId: String? = null
    private var pendingFetchAfterPong: Boolean = false
    private var timeoutJob: Job? = null
    private var elapsedJob: Job? = null

    init {
        if (isModuleActiveNative()) {
            setModuleActive(true)
        }

        // 统一监听静态广播接收器写入的心跳更新
        viewModelScope.launch {
            repository.lastHeartbeat.drop(1).collect { hb ->
                val pid = repository.targetPid.value
                if (hb > 0L && pid > 0) {
                    handleHostReady(pid)
                }
            }
        }

        // 统一监听静态广播接收器写入的新凭证，避免前台等待态卡住
        viewModelScope.launch {
            repository.latestToken.drop(1).collect { token ->
                if (token != null && _isFetching.value && token.id != ignoredTokenId) {
                    completeFetchSuccess(token)
                }
            }
        }
    }

    fun setBypassSignatureEnabled(enabled: Boolean) {
        repository.setBypassSignatureEnabled(enabled)
    }

    fun clearLogs() {
        repository.clearLogs()
    }

    /**
     * 模块自检测设置（仅在确认激活时更新，防止被假信号覆盖）
     */
    fun setModuleActive(active: Boolean) {
        if (active) {
            repository.setModuleActive(true)
        }
    }

    fun isModuleActiveNative(): Boolean {
        return false // 由 Xposed/libxposed hook 替换为 true
    }

    /**
     * 收到宿主进程回传的心跳 PONG
     */
    fun onPongReceived(pid: Int) {
        repository.updateHeartbeat(pid)
        handleHostReady(pid)
    }

    private fun handleHostReady(pid: Int) {
        _isTargetRunning.value = true
        if (pendingFetchAfterPong && _isFetching.value) {
            pendingFetchAfterPong = false
            _statusMessage.value = "宿主已就绪 (PID: $pid)，正在发送拉取指令..."
            sendPullBroadcast(IQOOApplication.instance)
        } else if (!_isFetching.value) {
            _statusMessage.value = "模块已在宿主中就绪 (PID: $pid)"
        }
        Log.i(TAG, "收到宿主回传 PONG 心跳 (PID: $pid)")
    }

    /**
     * 刷新环境状态（目标 App 安装与心跳存活状态）
     */
    fun refreshEnvironmentStatus(context: Context) {
        _isTargetInstalled.value = try {
            context.packageManager.getPackageInfo(TARGET_PKG, 0)
            true
        } catch (_: Exception) {
            false
        }

        val lastHb = repository.lastHeartbeat.value
        val pid = repository.targetPid.value
        _isTargetRunning.value = pid > 0 && System.currentTimeMillis() - lastHb < HEARTBEAT_TIMEOUT_MS

        sendPingBroadcast(context)
    }

    /**
     * 发起主动拉取凭证指令；若目标进程未就绪，先拉起并等待 PONG 后再补发 PULL
     */
    fun fetchToken(context: Context) {
        if (_isFetching.value) return
        _isFetching.value = true
        _fetchElapsedSeconds.value = 0
        currentNonce = SecurityUtil.generateNonce()

        startFetchTimers()

        if (!_isTargetRunning.value && _isTargetInstalled.value) {
            pendingFetchAfterPong = true
            _statusMessage.value = "正在拉起 iQOO 社区，等待宿主就绪..."
            launchTargetAppInternal(context)
            sendPingBroadcast(context)
        } else {
            pendingFetchAfterPong = false
            _statusMessage.value = "正在向 iQOO 社区发送拉取指令..."
            sendPullBroadcast(context)
        }
    }

    private fun sendPingBroadcast(context: Context) {
        try {
            val pingIntent = Intent(Constants.ACTION_PING).apply {
                setPackage(TARGET_PKG)
            }
            context.sendBroadcast(pingIntent)
        } catch (_: Exception) {
            // Ignore
        }
    }

    private fun sendPullBroadcast(context: Context) {
        try {
            val pullIntent = Intent(ACTION_PULL).apply {
                setPackage(TARGET_PKG)
                putExtra("nonce", currentNonce)
            }
            context.sendBroadcast(pullIntent)
            Log.i(TAG, "已发送显式拉取广播: $ACTION_PULL, nonce=$currentNonce")
        } catch (e: Exception) {
            cancelTimers()
            pendingFetchAfterPong = false
            _isFetching.value = false
            _statusMessage.value = "发送广播失败: ${e.message}"
        }
    }

    private fun startFetchTimers() {
        cancelTimers()
        elapsedJob = viewModelScope.launch {
            while (_isFetching.value) {
                delay(1000L)
                if (_isFetching.value) {
                    _fetchElapsedSeconds.value += 1
                }
            }
        }
        timeoutJob = viewModelScope.launch {
            delay(FETCH_TIMEOUT_MS)
            if (_isFetching.value) {
                cancelTimers()
                val wasWaitingHost = pendingFetchAfterPong
                pendingFetchAfterPong = false
                currentNonce = ""
                _isFetching.value = false
                _statusMessage.value = if (wasWaitingHost) {
                    "等待宿主心跳超时：请确认模块作用域已启用"
                } else {
                    "请求超时：目标进程可能未启动或 Hook 未命中"
                }
            }
        }
    }

    private fun cancelTimers() {
        timeoutJob?.cancel()
        elapsedJob?.cancel()
    }

    /**
     * 取消当前拉取等待
     */
    fun cancelFetch() {
        if (!_isFetching.value) return
        cancelTimers()
        pendingFetchAfterPong = false
        currentNonce = ""
        _isFetching.value = false
        _fetchElapsedSeconds.value = 0
        _statusMessage.value = "已取消本次获取"
    }

    /**
     * 处理收到的回传凭证结果（含 nonce 匹配防串包/重放）
     */
    fun onResultReceived(json: String?, sig: String?, nonce: String?) {
        if (json.isNullOrEmpty()) return

        if (!SecurityUtil.verifySignature(json, sig ?: "")) {
            Log.w(TAG, "接收到的结果 HMAC 签名校验未通过，丢弃数据")
            return
        }

        val token = TokenModel.fromJson(json) ?: return

        // 若正在进行主动拉取且响应携带了不匹配的 nonce，则忽略本次主动拉取结算
        if (_isFetching.value && currentNonce.isNotEmpty() && !nonce.isNullOrEmpty() && nonce != currentNonce) {
            Log.w(TAG, "收到不匹配的响应 nonce，继续等待当前拉取结果")
            ignoredTokenId = token.id
            repository.saveToken(token)
            return
        }

        ignoredTokenId = null
        repository.saveToken(token)
        completeFetchSuccess(token)
    }

    private fun completeFetchSuccess(token: TokenModel) {
        cancelTimers()
        pendingFetchAfterPong = false
        currentNonce = ""
        ignoredTokenId = null
        _isFetching.value = false
        _fetchElapsedSeconds.value = 0
        _statusMessage.value = "获取成功（来源：${token.source}）"
        Log.i(TAG, "成功保存来自 Hook 的 Token: userId=${token.userId}")
    }

    /**
     * 拉起 iQOO 社区（仅拉起进程，无需手动登录）
     */
    fun launchTargetApp(context: Context) {
        if (launchTargetAppInternal(context)) {
            _statusMessage.value = "已唤起 iQOO 社区进程"
        }
    }

    private fun launchTargetAppInternal(context: Context): Boolean {
        return try {
            val intent = context.packageManager.getLaunchIntentForPackage(TARGET_PKG)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                true
            } else {
                _statusMessage.value = "未找到 iQOO 社区应用"
                false
            }
        } catch (e: Exception) {
            _statusMessage.value = "唤起失败: ${e.message}"
            false
        }
    }

    fun clearHistory() {
        repository.clearHistory()
    }

    fun removeHistoryItem(item: TokenModel) {
        repository.removeHistoryItem(item)
    }

    companion object {
        private const val TAG = "IQOO_MainViewModel"
        const val TARGET_PKG = "com.iqoo.bbs"
        const val ACTION_PULL = "iqoobbs.action.PULL"
        private const val HEARTBEAT_TIMEOUT_MS = 60_000L
        private const val FETCH_TIMEOUT_MS = 15_000L
    }
}
