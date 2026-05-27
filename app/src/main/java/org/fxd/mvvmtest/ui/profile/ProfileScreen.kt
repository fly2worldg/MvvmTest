package org.fxd.mvvmtest.ui.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.fxd.mvvmtest.factory.ProfileViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    userId: String,
    viewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModelFactory(userId)
    )
) {
    // 收集 UI 状态（生命周期感知，自动处理配置变更）
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // 副作用处理（如显示 Snackbar）
    val snackbarHostState = remember { SnackbarHostState() }

    // 处理一次性事件（如保存成功提示）
    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            snackbarHostState.showSnackbar("保存成功！")
            viewModel.dismissSaveSuccess()
        }
    }

    // 处理错误提示
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.dismissError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("个人资料") },
                actions = {
                    // 下拉刷新按钮
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Default.Refresh, "刷新")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                // 首次加载显示全屏 Loading
                uiState.isLoading && uiState.user == null -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                // 有数据则显示内容
                uiState.user != null -> {
                    ProfileContent(
                        uiState = uiState,
                        onBioChange = viewModel::onBioInputChange,
                        onToggleEdit = viewModel::toggleEditMode,
                        onSave = viewModel::saveBio
                    )
                }
            }

            // 刷新时的半透明遮罩（保留内容可见）
            if (uiState.isRefreshing) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun ProfileContent(
    uiState: ProfileUiState,
    onBioChange: (String) -> Unit,
    onToggleEdit: () -> Unit,
    onSave: () -> Unit
) {
    val user = uiState.user!!

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 头像（占位）
        Surface(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = user.name.first().toString(),
                    style = MaterialTheme.typography.headlineLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 用户名
        Text(
            text = user.name,
            style = MaterialTheme.typography.headlineMedium
        )

        // 邮箱
        Text(
            text = user.email,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        // ===== 简介卡片（编辑/展示切换）=====
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "个人简介",
                        style = MaterialTheme.typography.titleMedium
                    )

                    // 编辑/取消 按钮
                    TextButton(onClick = onToggleEdit) {
                        Text(if (uiState.isEditingBio) "取消" else "编辑")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (uiState.isEditingBio) {
                    // 编辑模式
                    OutlinedTextField(
                        value = uiState.bioInput,
                        onValueChange = onBioChange,
                        label = { Text("简介") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = onSave,
                        enabled = !uiState.isLoading,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("保存")
                        }
                    }
                } else {
                    // 展示模式
                    Text(
                        text = user.bio.ifEmpty { "暂无简介" },
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (user.bio.isEmpty()) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }
        }
    }
}