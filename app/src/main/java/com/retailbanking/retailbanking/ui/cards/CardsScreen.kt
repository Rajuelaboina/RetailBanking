package com.retailbanking.retailbanking.ui.cards

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contactless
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.retailbanking.retailbanking.R
import com.retailbanking.retailbanking.ui.home.BankingUiState
import com.retailbanking.retailbanking.ui.home.CustomerDataState
import com.retailbanking.retailbanking.ui.theme.LocalRetailBankColors
import com.retailbanking.retailbanking.ui.theme.MonoAccountNumberStyle

data class BankCardUiModel(
    val id: String,
    val linkedAccountId: String,
    val title: String,
    val tierLabel: String,
    val maskedNumber: String,
    val expiry: String,
    val network: String,
    val linkedAccount: String,
    val contactlessLimit: String,
    val spendingLimit: String,
    val isCreditCard: Boolean,
)

val mockBankCards: List<BankCardUiModel> = listOf(
    BankCardUiModel(
        id = "card_debit_1234",
        linkedAccountId = "acc_current_1234",
        title = "Retail Debit Card",
        tierLabel = "RETAIL DEBIT",
        maskedNumber = "••••  ••••  ••••  1234",
        expiry = "08/29",
        network = "Visa Debit",
        linkedAccount = "Current Account (**** 1234)",
        contactlessLimit = "£100.00 per tap",
        spendingLimit = "£500.00 daily ATM limit",
        isCreditCard = false,
    ),
    BankCardUiModel(
        id = "card_credit_9012",
        linkedAccountId = "acc_credit_9012",
        title = "Platinum Credit Card",
        tierLabel = "PLATINUM CREDIT",
        maskedNumber = "••••  ••••  ••••  9012",
        expiry = "11/28",
        network = "Mastercard Platinum",
        linkedAccount = "Credit Card (**** 9012)",
        contactlessLimit = "£100.00 per tap",
        spendingLimit = "£5,000.00 credit limit",
        isCreditCard = true,
    ),
)

@Composable
fun CardsScreen(
    uiState: BankingUiState,
    onCardClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val retailBankColors = LocalRetailBankColors.current
    val cardHolderName = (uiState.dataState as? CustomerDataState.Success)
        ?.summary
        ?.customer
        ?.name
        ?.uppercase()
        ?: "RAJU ELABOINA"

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

            items(
                items = mockBankCards,
                key = { it.id },
            ) { card ->
                val gradientColors = if (card.isCreditCard) {
                    listOf(retailBankColors.creditCardStart, retailBankColors.creditCardEnd)
                } else {
                    listOf(retailBankColors.heroStart, retailBankColors.heroEnd)
                }
                val openDetailsCd = stringResource(R.string.card_open_details_cd, card.title)
                val isFrozen = card.id in uiState.frozenCardIds

                BankCardArtwork(
                    tierLabel = card.tierLabel,
                    maskedNumber = card.maskedNumber,
                    cardHolder = cardHolderName,
                    expiry = card.expiry,
                    gradientColors = gradientColors,
                    accentColor = retailBankColors.goldAccent,
                    textColor = retailBankColors.onHero,
                    isFrozen = isFrozen,
                    onClickLabel = openDetailsCd,
                    onClick = { onCardClick(card.id) },
                    modifier = Modifier
                        .semantics {
                            contentDescription =
                                "${card.title}, ending ${card.maskedNumber.takeLast(4)}, expires ${card.expiry}. $openDetailsCd"
                        }
                        .testTag("card_item_${card.id}"),
                )
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
internal fun BankCardArtwork(
    tierLabel: String,
    maskedNumber: String,
    cardHolder: String,
    expiry: String,
    gradientColors: List<Color>,
    accentColor: Color,
    textColor: Color,
    isFrozen: Boolean = false,
    onClickLabel: String? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            role = Role.Button,
            onClickLabel = onClickLabel,
            onClick = onClick,
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(206.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(gradientColors))
            .then(clickableModifier),
    ) {
        Image(
            painter = painterResource(id = R.drawable.bg_card_pattern),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
                .alpha(if (isFrozen) 0.12f else 0.24f),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = tierLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = accentColor,
                    )
                    if (isFrozen) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.errorContainer,
                        ) {
                            Text(
                                text = stringResource(R.string.card_status_frozen).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Icon(
                    imageVector = Icons.Filled.Contactless,
                    contentDescription = "Contactless enabled",
                    tint = textColor.copy(alpha = if (isFrozen) 0.4f else 0.85f),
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
