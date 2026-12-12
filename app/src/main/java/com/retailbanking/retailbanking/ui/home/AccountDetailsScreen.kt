package com.retailbanking.retailbanking.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.retailbanking.retailbanking.R
import com.retailbanking.retailbanking.domain.model.AccountType
import com.retailbanking.retailbanking.domain.model.BankAccount
import com.retailbanking.retailbanking.domain.model.MockTransaction
import com.retailbanking.retailbanking.ui.theme.LocalRetailBankColors
import com.retailbanking.retailbanking.ui.theme.MonoAccountNumberStyle
import com.retailbanking.retailbanking.ui.theme.MonoBalanceStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountDetailsScreen(
    account: BankAccount?,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val retailBankColors = LocalRetailBankColors.current

    Scaffold(
        modifier = modifier.testTag("account_details_screen"),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = account?.title ?: stringResource(R.string.account_details_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("account_details_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                },
                windowInsets = WindowInsets(0.dp),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { innerPadding ->
        if (account == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Account unavailable.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            return@Scaffold
        }

        val cardGradient = if (account.type == AccountType.CREDIT_CARD) {
            listOf(retailBankColors.creditCardStart, retailBankColors.creditCardEnd)
        } else {
            listOf(retailBankColors.heroStart, retailBankColors.heroEnd)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item(key = "detail_card") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.extraLarge)
                            .background(Brush.linearGradient(cardGradient)),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.bg_card_pattern),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .alpha(0.20f),
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Text(
                                text = account.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = retailBankColors.goldAccent,
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = stringResource(R.string.account_available_balance),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = retailBankColors.onHero.copy(alpha = 0.78f),
                                )
                                Text(
                                    text = account.formattedBalance,
                                    style = MaterialTheme.typography.displaySmall,
                                    color = retailBankColors.onHero,
                                    modifier = Modifier.testTag("account_details_balance"),
                                )
                            }

                            HorizontalDivider(
                                color = retailBankColors.goldAccent.copy(alpha = 0.25f),
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = stringResource(R.string.account_number_label),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = retailBankColors.onHero.copy(alpha = 0.7f),
                                    )
                                    Text(
                                        text = account.maskedNumber,
                                        style = MonoAccountNumberStyle,
                                        color = retailBankColors.onHero,
                                    )
                                }

                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = stringResource(R.string.account_sort_code_label),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = retailBankColors.onHero.copy(alpha = 0.7f),
                                    )
                                    Text(
                                        text = account.sortCode,
                                        style = MonoAccountNumberStyle,
                                        color = retailBankColors.onHero,
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "terms_card") {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.account_rate_or_limit_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = account.termsSummary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }

                item(key = "activity_header") {
                    Text(
                        text = stringResource(R.string.account_recent_activity),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .semantics { heading() },
                    )
                }

                items(
                    items = account.recentTransactions,
                    key = { it.id },
                ) { tx ->
                    TransactionRow(transaction = tx)
                }

                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun TransactionRow(transaction: MockTransaction) {
    val retailBankColors = LocalRetailBankColors.current

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = transaction.merchant,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${transaction.category} • ${transaction.dateLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = transaction.formattedAmount,
                style = MonoBalanceStyle.copy(fontSize = MaterialTheme.typography.titleSmall.fontSize),
                color = if (transaction.isCredit) {
                    retailBankColors.positiveAmount
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
        }
    }
}
