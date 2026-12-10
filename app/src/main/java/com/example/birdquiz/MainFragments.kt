package com.example.birdquiz

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MainHeaderFragment(
    rotation: Float,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(R.drawable.bird_main),
            contentDescription = stringResource(R.string.bird_image_description),
            modifier = Modifier
                .size(160.dp)
                .rotate(rotation)
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacer_small)))
        Text(
            text = stringResource(R.string.main_title),
            fontSize = dimensionResource(R.dimen.title_size).value.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacer_small)))
        Text(
            text = stringResource(R.string.main_subtitle),
            fontSize = dimensionResource(R.dimen.subtitle_size).value.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun MainActionsFragment(
    onStartQuizClick: () -> Unit,
    onCatalogClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Button(
            onClick = onStartQuizClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.button_height))
        ) {
            Text(
                text = stringResource(R.string.btn_start_quiz),
                fontSize = dimensionResource(R.dimen.button_text_size).value.sp
            )
        }
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacer_small)))
        OutlinedButton(
            onClick = onCatalogClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.button_height))
        ) {
            Text(
                text = stringResource(R.string.btn_bird_catalog),
                fontSize = dimensionResource(R.dimen.button_text_size).value.sp
            )
        }
    }
}