package de.janhopp.luebeckmensawidget.ui.activity

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.janhopp.luebeckmensawidget.R
import de.janhopp.luebeckmensawidget.api.model.Meal
import de.janhopp.luebeckmensawidget.api.model.MensaDay
import de.janhopp.luebeckmensawidget.api.model.PriceGroup
import de.janhopp.luebeckmensawidget.api.model.filterByDiet
import de.janhopp.luebeckmensawidget.api.model.filterDeals
import de.janhopp.luebeckmensawidget.api.model.formatPrice
import de.janhopp.luebeckmensawidget.api.model.getFor
import de.janhopp.luebeckmensawidget.ui.utils.resId
import de.janhopp.luebeckmensawidget.ui.utils.stringRes
import de.janhopp.luebeckmensawidget.widget.MensaWidgetConfig

@Composable
fun MensaDayView(
    modifier: Modifier = Modifier,
    day: MensaDay,
    widgetConfig: MensaWidgetConfig,
) {
    val (_, useEmoji, priceGroup, filterDeals, _, locations, allergens, dietFilter) = widgetConfig
    val allergenCodes = allergens.map { it.code }
    val mealsInSelectedLocations = day.meals.filter { meal -> meal.location.code in locations.map { it.code }.toSet() }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 4.dp),
        ) {
            val meals = mealsInSelectedLocations
                .filterDeals(isEnabled = filterDeals)
                .filterByDiet(dietFilter)
            val mealsByLocation = meals.groupBy { it.location.code }
            items(locations.toList()) { location ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(size = 16.dp),
                        )
                ) {
                    Text(
                        text = location.stringRes(),
                        modifier = Modifier
                            .padding(start = 16.dp, top = 6.dp, bottom = 4.dp)
                            .padding(top = 8.dp),
                        color =  MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )

                    Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                        val mealsAtLocation = mealsByLocation[location.code]
                        if (mealsAtLocation.isNullOrEmpty())
                            MensaErrorView(
                                imageRes = R.drawable.no_food,
                                errorMessage = stringResource(R.string.error_empty_menu),
                            )
                        else
                            mealsAtLocation.forEach { meal ->
                                MealView(meal, useEmoji, priceGroup, allergenCodes)
                            }
                    }
                }
            }
        }
    }
}

@Composable
fun MealView(
    meal: Meal,
    useEmoji: Boolean,
    priceGroup: PriceGroup,
    allergenCodes: List<String>,
) {
    Column(
        modifier = Modifier.padding(8.dp)
    ) {
        Text(
            text = if (useEmoji) meal.widgetName else meal.name,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
        )

        val warnAllergens = meal.allergens.filter { it.code in allergenCodes }
            .mapNotNull { it.resId()?.let { id -> stringResource(id) } }
            .joinToString()
        if (warnAllergens.isNotEmpty())
            Text(text = "⚠️ $warnAllergens")

        val price = meal.price.getFor(priceGroup).formatPrice()
        if (price != null) Text(text = price)
    }
}
