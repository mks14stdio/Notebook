package ru.mks14.notebook.ui.share.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import notebook.shared.generated.resources.Res
import notebook.shared.generated.resources.ic_arrow_back
import org.jetbrains.compose.resources.painterResource

@Composable
fun TopBarWithClose(onBack: () -> Unit, title: @Composable () -> Unit = {}, actions: @Composable RowScope.() -> Unit = {}) {
    TopAppBar(
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    painter = painterResource(Res.drawable.ic_arrow_back),
                    contentDescription = "To back"
                )
            }
        },
        title = title,
        actions = actions
    )
}