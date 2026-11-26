package ru.nto.guestmanagement.mobile.task.a1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.model.PassDetails
import ru.nto.guestmanagement.mobile.ui.TestIds
import java.time.format.DateTimeFormatter

@Composable
fun PassHolderCard(pass: PassDetails, modifier: Modifier = Modifier) {
    val dateFmt = DateTimeFormatter.ofPattern("dd.MM.yyyy")
    val timeFmt = DateTimeFormatter.ofPattern("HH:mm")
    val fullFmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")

    val periodText = if (pass.validFrom.toLocalDate() == pass.validTo.toLocalDate()) {
        stringResource(
            R.string.pass_valid_same_day,
            pass.validFrom.format(dateFmt),
            pass.validFrom.format(timeFmt),
            pass.validTo.format(timeFmt)
        )
    } else {
        stringResource(
            R.string.pass_valid_range,
            pass.validFrom.format(fullFmt),
            pass.validTo.format(fullFmt)
        )
    }

    val limitText = if (pass.maxEntries == 1) {
        stringResource(R.string.pass_single_entry)
    } else {
        val lastTwo = pass.maxEntries % 100
        val lastOne = pass.maxEntries % 10
        val res = if (lastTwo in 11..14) {
            R.string.pass_entries_limit_many
        } else if (lastOne == 1) {
            R.string.pass_entries_limit_one
        } else if (lastOne in 2..4) {
            R.string.pass_entries_limit_few
        } else {
            R.string.pass_entries_limit_many
        }
        stringResource(res, pass.maxEntries)
    }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = pass.visitor.fullName,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.testTag(TestIds.PASS_HOLDER)
            )

            val org = pass.visitor.organization
            if (!org.isNullOrBlank()) {
                Text(
                    text = org,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.testTag(TestIds.PASS_ORGANIZATION)
                )
            }

            Text(
                text = periodText,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.testTag(TestIds.PASS_VALID_PERIOD)
            )

            Text(
                text = limitText,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.testTag(TestIds.PASS_ENTRIES_LIMIT)
            )
        }
    }
}
