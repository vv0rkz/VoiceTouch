/**
 * Validation landing helpers
 * 96 MUST — lead capture via Tally (preferred) or Formspree
 */

(function () {
  const utmRaw = sessionStorage.getItem('validation_utm');
  if (utmRaw) {
    console.info('[validation] UTM captured:', JSON.parse(utmRaw));
  }

  // Optional: Metrika goal on Tally submit — call ym(ID, 'reachGoal', 'lead_submit')
  // when using custom form instead of Tally iframe events
})();
