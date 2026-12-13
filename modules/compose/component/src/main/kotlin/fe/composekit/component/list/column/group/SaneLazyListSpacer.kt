package fe.composekit.component.list.column.group

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import fe.composekit.component.ContentType
import fe.composekit.component.list.column.SaneLazyColumnDefaults

@Composable
public fun SaneLazyListSpacer(height: Dp = SaneLazyColumnDefaults.DividerHeight) {
    Spacer(modifier = Modifier.height(height))
}

public fun LazyListScope.spacerItem(height: Dp = SaneLazyColumnDefaults.DividerHeight) {
    item(contentType = ContentType.Spacer) {
        SaneLazyListSpacer(height = height)
    }
}
