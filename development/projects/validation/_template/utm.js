/**
 * UTM capture — 73 SHOULD Metrika companion
 * Stores utm_* in sessionStorage for Tally hidden fields or manual log
 */
(function () {
  const params = new URLSearchParams(window.location.search);
  const keys = ['utm_source', 'utm_medium', 'utm_campaign', 'utm_content'];
  const utm = {};
  keys.forEach((k) => {
    const v = params.get(k);
    if (v) utm[k] = v;
  });
  if (Object.keys(utm).length) {
    sessionStorage.setItem('validation_utm', JSON.stringify(utm));
  }
})();
