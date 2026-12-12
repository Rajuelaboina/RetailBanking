package com.retailbanking.retailbanking.ui.cards

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contactless
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.retailbanking.retailbanking.R
import com.retailbanking.retailbanking.ui.home.BankingUiState
import com.retailbanking.retailbanking.ui.home.CustomerDataState
import com.retailbanking.retailbanking.ui.theme.LocalSterlingColors
import com.retailbanking.retailbanking.ui.theme.MonoAccountNumberStyle

@Composable
fun CardsScreen(
    uiState: BankingUiState,
    modifier: Modifier = Modifier,
) {
    val sterlingColors = LocalSterlingColors.current
    val cardHolderName = (uiState.dataState as? CustomerDataState.Success)
        ?.summary
        ?.customer
        ?.name
        ?.uppercase()
        ?: "RETAIL BANKING CUSTOMER"

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("cards_screen"),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item(key = "cards_header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.cards_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        text = stringResource(R.string.cards_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item(key = "debit_card_visual") {
                BankCardArtwork(
                    tierLabel = "RETAIL DEBIT",
                    maskedNumber = "••••  ••••  ••••  1234",
                    cardHolder = cardHolderName,
                    expiry = "08/29",
                    gradientColors = listOf(sterlingColors.heroStart, sterlingColors.heroEnd),
                    accentColor = sterlingColors.goldAccent,
                    textColor = sterlingColors.onHero,
                )
            }

            item(key = "credit_card_visual") {
                BankCardArtwork(
                    tierLabel = "PLATINUM CREDIT",
                    maskedNumber = "••••  ••••  ••••  9012",
                    cardHolder = cardHolderName,
                    expiry = "11/28",
                    gradientColors = listOf(sterlingColors.creditCardStart, sterlingColors.creditCardEnd),
                    accentColor = sterlingColors.goldAccent,
                    textColor = sterlingColors.onHero,
                )
            }

            item(key = "cards_placeholder_notice") {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CreditCard,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondary,
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.cards_placeholder_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Text(
                                text = stringResource(R.string.cards_placeholder_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun BankCardArtwork(
    tierLabel: String,
    maskedNumber: String,
    cardHolder: String,
    expiry: String,
    gradientColors: List<Color>,
    accentColor: Color,
    textColor: Color,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(206.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(gradientColors)),
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_card_pattern_1797053122747),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
                .alpha(0.24f),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(22.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = tierLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = accentColor,
                )
                Icon(
                    imageVector = Icons.Filled.Contactless,
                    contentDescription = "Contactless enabled",
                    tint = textColor.copy(alpha = 0.85f),
                    modifier = Modifier.size(22.dp),
                )
            }

            Text(
                text = maskedNumber,
                style = MonoAccountNumberStyle.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize),
                color = textColor,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "CARDHOLDER",
                        style = MaterialTheme.typography.labelSmall,
                        color = textColor.copy(alpha = 0.62f),
                    )
                    Text(
                        text = cardHolder,
                        style = MaterialTheme.typography.labelLarge,
                        color = textColor,
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "EXPIRES",
                        style = MaterialTheme.typography.labelSmall,
                        color = textColor.copy(alpha = 0.62f),
                    )
                    Text(
                        text = expiry,
                        style = MonoAccountNumberStyle,
                        color = textColor,
                    )
                }
            }
        }
    }
}
