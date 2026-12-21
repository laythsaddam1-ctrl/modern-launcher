package com.noor.tv;

/** Astronomical prayer-time calculation. Pure Java, works offline. */
public final class Prayer {
    private Prayer() {}

    public static final String[] METHOD_NAMES = {
        "رابطة العالم الإسلامي", "أم القرى", "الهيئة المصرية", "الجعفري"};
    // fajr angle, isha angle, isha minutes after maghrib, maghrib angle
    private static final double[][] METHODS = {
        {18, 17, 0, 0.833}, {18.5, 0, 90, 0.833}, {19.5, 17.5, 0, 0.833}, {16, 14, 0, 4}};

    private static double sin(double d) { return Math.sin(Math.toRadians(d)); }
    private static double cos(double d) { return Math.cos(Math.toRadians(d)); }
    private static double mod(double a, double n) { return ((a % n) + n) % n; }

    /** Returns {declination, equation of time in hours}. */
    private static double[] sun(double jd) {
        double d = jd - 2451545.0;
        double g = mod(357.529 + 0.98560028 * d, 360);
        double q = mod(280.459 + 0.98564736 * d, 360);
        double l = mod(q + 1.915 * sin(g) + 0.020 * sin(2 * g), 360);
        double e = 23.439 - 0.00000036 * d;
        double ra = Math.toDegrees(Math.atan2(cos(e) * sin(l), cos(l))) / 15;
        double dec = Math.toDegrees(Math.asin(sin(e) * sin(l)));
        double eqt = q / 15 - mod(ra, 24);
        if (eqt > 12) eqt -= 24;
        if (eqt < -12) eqt += 24;
        return new double[]{dec, eqt};
    }

    private static double julian(int y, int m, int day) {
        if (m <= 2) { y -= 1; m += 12; }
        int a = y / 100;
        int b = 2 - a + a / 4;
        return Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (m + 1)) + day + b - 1524.5;
    }

    private static double hourAngle(double altitude, double lat, double dec) {
        double v = (sin(altitude) - sin(lat) * sin(dec)) / (cos(lat) * cos(dec));
        return Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, v)))) / 15;
    }

    /** Minutes from local midnight: fajr, sunrise, dhuhr, asr, maghrib, isha. */
    public static int[] times(int y, int m, int d, double lat, double lng, double tz, int method) {
        double[] p = METHODS[method];
        double[] s = sun(julian(y, m, d) + 0.5 - lng / 360);
        double dec = s[0];
        double noon = 12 - s[1] + tz - lng / 15;
        double asrAlt = Math.toDegrees(Math.atan(1 / (1 + Math.tan(Math.toRadians(Math.abs(lat - dec))))));
        double maghrib = noon + hourAngle(-p[3], lat, dec);
        double isha = p[2] > 0 ? maghrib + p[2] / 60 : noon + hourAngle(-p[1], lat, dec);
        double[] t = {
            noon - hourAngle(-p[0], lat, dec), noon - hourAngle(-0.833, lat, dec),
            noon, noon + hourAngle(asrAlt, lat, dec), maghrib, isha};
        int[] out = new int[6];
        for (int i = 0; i < 6; i++) out[i] = (int) Math.round(mod(t[i], 24) * 60);
        return out;
    }
}
