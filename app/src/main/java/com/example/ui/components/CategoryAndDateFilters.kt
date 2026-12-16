package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.LanguageMode
import com.example.data.model.NewsCategory
import com.example.ui.theme.SfLavenderStart
import com.example.ui.theme.SfRoyalPurple
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun CategoryGrid(
    selectedCategory: NewsCategory?,
    languageMode: LanguageMode,
    onSelectCategory: (NewsCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val rows = NewsCategory.entries.chunked(3)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { category ->
                    val isSelected = selectedCategory == category
                    CategoryGridTile(
                        category = category,
                        isSelected = isSelected,
                        languageMode = languageMode,
                        onClick = { onSelectCategory(category) },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(3 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CategoryGridTile(
    category: NewsCategory,
    isSelected: Boolean,
    languageMode: LanguageMode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon: ImageVector = when (category) {
        NewsCategory.NATIONAL -> Icons.Filled.Flag
        NewsCategory.INTERNATIONAL -> Icons.Filled.Public
        NewsCategory.ECONOMY -> Icons.Filled.AccountBalance
        NewsCategory.SCIENCE_TECH -> Icons.Filled.RocketLaunch
        NewsCategory.ENVIRONMENT -> Icons.Filled.Eco
        NewsCategory.DEFENCE -> Icons.Filled.Shield
        NewsCategory.SPORTS -> Icons.Filled.EmojiEvents
        NewsCategory.AWARDS -> Icons.Filled.MilitaryTech
        NewsCategory.APPOINTMENTS -> Icons.Filled.Badge
        NewsCategory.SCHEMES -> Icons.Filled.Policy
        NewsCategory.IMPORTANT_DAYS -> Icons.Filled.CalendarToday
        NewsCategory.SUMMITS -> Icons.Filled.Groups
        NewsCategory.REPORTS -> Icons.Filled.QueryStats
        NewsCategory.BOOKS_AUTHORS -> Icons.Filled.MenuBook
        NewsCategory.PERSONALITIES -> Icons.Filled.Person
        NewsCategory.STATE_GK -> Icons.Filled.LocationCity
    }
    val label = when (languageMode) {
        LanguageMode.HINDI -> category.titleHi
        else -> category.shortLabel
    }

    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("category_${category.name.lowercase()}"),
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) SfLavenderStart else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) SfRoyalPurple else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = category.titleEn,
                tint = if (isSelected) SfRoyalPurple else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                ),
                color = if (isSelected) SfRoyalPurple else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun DateSelectorStrip(
    dates: List<String>,
    selectedDate: String?,
    onSelectDate: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "all_dates") {
            DateChip(
                label = "All Dates",
                isSelected = selectedDate == null,
                onClick = { onSelectDate(null) },
                testTag = "date_chip_all"
            )
        }
        items(dates, key = { it }) { dateStr ->
            DateChip(
                label = formatFriendlyDate(dateStr),
                isSelected = selectedDate == dateStr,
                onClick = { onSelectDate(dateStr) },
                testTag = "date_chip_$dateStr"
            )
        }
    }
}

@Composable
private fun DateChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag),
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) SfRoyalPurple else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) SfRoyalPurple else MaterialTheme.colorScheme.outline
        )
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelLarge,
            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

fun formatFriendlyDate(isoDate: String): String {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val cal = Calendar.getInstance()
    val today = fmt.format(cal.time)
    cal.add(Calendar.DAY_OF_YEAR, -1)
    val yesterday = fmt.format(cal.time)

    return when (isoDate) {
        today -> "Today"
        yesterday -> "Yesterday"
        else -> runCatching {
            val parsed = fmt.parse(isoDate)
            if (parsed != null) SimpleDateFormat("dd MMM", Locale.ENGLISH).format(parsed) else isoDate
        }.getOrDefault(isoDate)
    }
}
