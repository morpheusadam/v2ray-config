package com.v2ray.ang.ui.telegram

import android.content.Intent
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.v2ray.ang.R
import com.v2ray.ang.automode.telegram.TgProxy
import com.v2ray.ang.extension.toast
import com.v2ray.ang.extension.toastSuccess
import com.v2ray.ang.ui.base.BaseComponentActivity
import com.v2ray.ang.ui.compose.AppTopBar
import com.v2ray.ang.ui.compose.ItemDivider
import com.v2ray.ang.util.Utils

/** Telegram proxies that answered from this phone just now: tap to use one, copy one, or copy them all. */
class TelegramProxyActivity : BaseComponentActivity() {
    private val viewModel: TelegramProxyViewModel by viewModels()

    @Composable
    override fun ScreenContent() {
        val state by viewModel.state.collectAsStateWithLifecycle()
        TelegramProxyScreen(
            state = state,
            onBackClick = { finish() },
            onAgain = viewModel::start,
            onOpen = ::open,
            onCopy = { list ->
                Utils.setClipboard(this, list.joinToString("\n") { it.link })
                toastSuccess(R.string.toast_success)
            },
        )
    }

    private fun open(proxy: TgProxy) {
        runCatching { startActivity(Intent(Intent.ACTION_VIEW, proxy.appLink.toUri())) }
            .onFailure { toast(R.string.telegram_proxy_no_app) }
    }
}

@Composable
private fun TelegramProxyScreen(
    state: TelegramProxyViewModel.State,
    onBackClick: () -> Unit,
    onAgain: () -> Unit,
    onOpen: (TgProxy) -> Unit,
    onCopy: (List<TgProxy>) -> Unit,
) {
    Scaffold(
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.title_telegram_proxy),
                onBackClick = onBackClick,
                isLoading = state.running,
                actions = {
                    TextButton(onClick = onAgain, enabled = !state.running) {
                        Text(stringResource(R.string.telegram_proxy_again))
                    }
                },
            )
        },
    ) { inner ->
        Column(Modifier.fillMaxSize().padding(inner)) {
            Text(
                text = when {
                    state.running -> stringResource(R.string.telegram_proxy_testing, state.tested, state.total, state.rows.size)
                    state.rows.isEmpty() -> stringResource(R.string.telegram_proxy_none)
                    else -> stringResource(R.string.telegram_proxy_hint)
                },
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(16.dp, 12.dp),
            )
            if (state.rows.isNotEmpty()) {
                Button(
                    onClick = { onCopy(state.rows.map { it.proxy }) },
                    modifier = Modifier.fillMaxWidth().padding(16.dp, 0.dp, 16.dp, 8.dp),
                ) { Text(stringResource(R.string.telegram_proxy_copy_all, state.rows.size)) }
            }
            LazyColumn(Modifier.fillMaxSize()) {
                items(state.rows, key = { "${it.proxy.host}:${it.proxy.port}" }) { row ->
                    Row(
                        Modifier.fillMaxWidth().clickable { onOpen(row.proxy) }.padding(start = 16.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(row.proxy.host, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            stringResource(R.string.telegram_proxy_ms, row.ms),
                            Modifier.padding(horizontal = 8.dp),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        IconButton(onClick = { onCopy(listOf(row.proxy)) }) {
                            Icon(painterResource(R.drawable.ic_copy), stringResource(R.string.telegram_proxy_copy))
                        }
                    }
                    ItemDivider()
                }
            }
        }
    }
}
