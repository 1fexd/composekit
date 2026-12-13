package fe.composekit.component.list.column.group

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import fe.composekit.component.ContentType
import fe.composekit.component.list.column.SaneLazyColumnDefaults

public fun LazyListScope.horizontalDividerItem(height: Dp = SaneLazyColumnDefaults.DividerHeight) {
    item(contentType = ContentType.Divider) {
        HorizontalDivider(modifier = Modifier.padding(height))
    }
}
