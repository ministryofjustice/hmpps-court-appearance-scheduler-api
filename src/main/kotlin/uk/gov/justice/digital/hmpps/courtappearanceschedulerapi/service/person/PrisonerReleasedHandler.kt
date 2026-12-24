package uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.service.person

import org.springframework.stereotype.Service
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.context.SchedulerContext
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.context.set
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.domain.DataSource
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.events.domain.PrisonerMovementInformation.Companion.RELEASED_REASONS
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.events.domain.PrisonerMovementInformation.Companion.SENT_TO_COURT_REASON
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.events.domain.PrisonerReleased
import java.time.ZoneId

@Service
class PrisonerReleasedHandler(private val statusUpdater: PrisonerMovementStatusUpdater) {
  fun handle(event: PrisonerReleased) {
    val info = event.additionalInformation
    SchedulerContext.get().copy(reason = event.description, source = DataSource.NOMIS).set()
    when (info.reason) {
      SENT_TO_COURT_REASON -> statusUpdater.startScheduled(
        info.nomsNumber,
        event.occurredAt.withZoneSameInstant(ZoneId.of("Europe/London")).toLocalDate(),
      )

      in RELEASED_REASONS -> statusUpdater.completeInProgress(info.nomsNumber)
    }
  }
}
