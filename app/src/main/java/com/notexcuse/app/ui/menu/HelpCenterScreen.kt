package com.notexcuse.app.ui.menu

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.notexcuse.app.core.AppLanguage
import com.notexcuse.app.core.HelpCenterData
import com.notexcuse.app.ui.components.NeCard
import com.notexcuse.app.ui.theme.NeColors
import com.notexcuse.app.ui.theme.NotoSansBengaliFontFamily

@Composable
fun HelpCenterContent(language: AppLanguage) {
    var searchQuery by remember { mutableStateOf("") }
    val expandedSectionIds = remember { mutableStateMapOf<String, Boolean>().apply { put("getting_started", true) } }
    val expandedItemIds = remember { mutableStateMapOf<String, Boolean>() }

    val filteredSections = remember(searchQuery) {
        HelpCenterData.sections.mapNotNull { section ->
            val matchingItems = section.items.filter { it.matches(searchQuery) }
            if (matchingItems.isEmpty()) null else section.copy(items = matchingItems)
        }
    }

    val isSearching = searchQuery.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                placeholder = {
                    Text(
                        text = if (language == AppLanguage.BENGALI) {
                            "সাহায্য খুঁজুন (যেমন: শুক্রবার, ইমার্জেন্সি, পারমিশন)..."
                        } else {
                            "Search Help (e.g. Friday, emergency, restricted)..."
                        },
                        fontFamily = if (language == AppLanguage.BENGALI) NotoSansBengaliFontFamily else null
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("help_center_search_input")
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filteredSections.isEmpty()) {
                item {
                    NeCard {
                        Text(
                            text = if (language == AppLanguage.BENGALI) {
                                "\"$searchQuery\" সম্পর্কিত কোনো তথ্য পাওয়া যায়নি।"
                            } else {
                                "No help topics matched \"$searchQuery\"."
                            },
                            fontFamily = if (language == AppLanguage.BENGALI) NotoSansBengaliFontFamily else null,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(filteredSections, key = { it.id }) { section ->
                    val sectionExpanded = isSearching || (expandedSectionIds[section.id] == true)
                    NeCard(borderColor = if (sectionExpanded) NeColors.Emerald.copy(alpha = 0.45f) else NeColors.SurfaceBorder) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { expandedSectionIds[section.id] = !sectionExpanded }
                                .testTag("help_section_${section.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = section.title(language),
                                fontFamily = if (language == AppLanguage.BENGALI) NotoSansBengaliFontFamily else null,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = NeColors.Emerald,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = if (sectionExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = if (sectionExpanded) "Collapse section" else "Expand section",
                                tint = NeColors.Emerald
                            )
                        }

                        AnimatedVisibility(visible = sectionExpanded) {
                            Column(modifier = Modifier.padding(top = 6.dp)) {
                                section.items.forEachIndexed { index, item ->
                                    if (index > 0) {
                                        HorizontalDivider(
                                            color = NeColors.SurfaceBorder.copy(alpha = 0.6f),
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        )
                                    }
                                    val itemExpanded = isSearching || (expandedItemIds[item.id] == true)
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { expandedItemIds[item.id] = !itemExpanded }
                                            .padding(vertical = 6.dp)
                                            .testTag("help_item_${item.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = item.question(language),
                                                fontFamily = if (language == AppLanguage.BENGALI) NotoSansBengaliFontFamily else null,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = NeColors.TextPrimary,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Icon(
                                                imageVector = if (itemExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                                contentDescription = null,
                                                tint = NeColors.TextSecondary
                                            )
                                        }
                                        AnimatedVisibility(visible = itemExpanded) {
                                            Text(
                                                text = item.answer(language),
                                                fontFamily = if (language == AppLanguage.BENGALI) NotoSansBengaliFontFamily else null,
                                                style = MaterialTheme.typography.bodySmall,
                                                lineHeight = if (language == AppLanguage.BENGALI) 21.sp else 18.sp,
                                                color = NeColors.TextSecondary,
                                                modifier = Modifier.padding(top = 4.dp, bottom = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}
