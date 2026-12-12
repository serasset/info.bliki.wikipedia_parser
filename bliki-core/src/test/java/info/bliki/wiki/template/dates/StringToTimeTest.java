package info.bliki.wiki.template.dates;

import org.junit.Ignore;
import org.junit.Test;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class StringToTimeTest {

  @Test
  public void testNowPlus2Days() throws Exception {
    final Date date = (Date) StringToTime.date("now +2 days");
    assertThat(date).isAfter(new Date());
  }

  @Test
  public void testNowPlus2DaysWithSpace() throws Exception {
    final Date date = (Date) StringToTime.date("now + 2 days");
    assertThat(date).isAfter(new Date());
  }

  @Test
  public void testMySqlDateFormat() {
    Date now = now();
    Calendar cal = Calendar.getInstance();
    cal.setTime(now);

    cal.set(Calendar.MONTH, Calendar.OCTOBER);
    cal.set(Calendar.DATE, 26);
    cal.set(Calendar.YEAR, 1981);
    cal.set(Calendar.HOUR_OF_DAY, 15);
    cal.set(Calendar.MINUTE, 26);
    cal.set(Calendar.SECOND, 3);
    cal.set(Calendar.MILLISECOND, 435);

    assertEquals(new Date(cal.getTimeInMillis()), new StringToTime("1981-10-26 15:26:03.435", now));
  }

  @Ignore
  @Test
  public void testISO8601() {
    Date now = now();
    Calendar cal = Calendar.getInstance();
    cal.setTime(now);

    cal.set(Calendar.MONTH, Calendar.OCTOBER);
    cal.set(Calendar.DATE, 26);
    cal.set(Calendar.YEAR, 1981);
    cal.set(Calendar.HOUR_OF_DAY, 15);
    cal.set(Calendar.MINUTE, 25);
    cal.set(Calendar.SECOND, 2);
    cal.set(Calendar.MILLISECOND, 435);
    cal.set(Calendar.ZONE_OFFSET, 0);

    assertEquals(new Date(cal.getTimeInMillis()),
        new StringToTime("1981-10-26T15:25:02.435+00:00", now));
    assertEquals(new Date(cal.getTimeInMillis()),
        new StringToTime("1981-10-26T15:25:02.435Z", now));
    assertEquals(new Date(cal.getTimeInMillis()),
        new StringToTime("1981-10-26T15:25:02.435", now));

    cal.set(Calendar.MILLISECOND, 0);
    cal.set(Calendar.ZONE_OFFSET, 0);

    assertEquals(new Date(cal.getTimeInMillis()),
        new StringToTime("1981-10-26T15:25:02", now));

  }

  @Test
  public void test1200Seconds() {
    Date now = now();
    Calendar cal = Calendar.getInstance();
    cal.setTime(now);

    cal.set(Calendar.SECOND, cal.get(Calendar.SECOND) + 1200);
    assertTrue(new Date(cal.getTimeInMillis()).equals(new StringToTime("+1200 s", now)));
    assertFalse(new Date(cal.getTimeInMillis()).equals(new StringToTime("+1 s", now)));
  }

  @Test
  public void testVariousExpressionsOfTimeOfDay() {
    Date now = now();
    Calendar cal = Calendar.getInstance();
    cal.setTime(now);

    cal.set(Calendar.HOUR_OF_DAY, 23);
    cal.set(Calendar.MINUTE, 59);
    cal.set(Calendar.SECOND, 59);
    cal.set(Calendar.MILLISECOND, 0);
    assertEquals(new Date(cal.getTimeInMillis()), new StringToTime("11:59:59 PM", now));
    assertEquals(new Date(cal.getTimeInMillis()), new StringToTime("23:59:59", now));

    cal.set(Calendar.SECOND, 0);
    assertEquals(new Date(cal.getTimeInMillis()), new StringToTime("23:59", now));
    assertEquals(new Date(cal.getTimeInMillis()), new StringToTime("11:59 PM", now));

    cal.set(Calendar.MILLISECOND, 123);
    assertEquals(new Date(cal.getTimeInMillis()), new StringToTime("23:59:00.123", now));

    cal.set(Calendar.MONTH, Calendar.OCTOBER);
    cal.set(Calendar.DATE, 26);
    cal.set(Calendar.YEAR, 1981);
    cal.set(Calendar.HOUR_OF_DAY, 15);
    cal.set(Calendar.MINUTE, 27);
    cal.set(Calendar.SECOND, 0);
    cal.set(Calendar.MILLISECOND, 0);
    assertEquals(new Date(cal.getTimeInMillis()),
        new StringToTime("October 26, 1981 3:27:00 PM", now));

    cal.set(Calendar.HOUR, 5);
    cal.set(Calendar.MINUTE, 0);
    cal.set(Calendar.SECOND, 0);
    cal.set(Calendar.AM_PM, Calendar.PM);
    assertEquals(new Date(cal.getTimeInMillis()), new StringToTime("10/26/81 5PM", now));

    cal.setTime(now);
    cal.set(Calendar.DATE, cal.get(Calendar.DATE) + 1);
    cal.set(Calendar.HOUR, 5);
    cal.set(Calendar.MINUTE, 0);
    cal.set(Calendar.SECOND, 0);
    cal.set(Calendar.MILLISECOND, 0);
    cal.set(Calendar.AM_PM, Calendar.PM);
    assertEquals(new Date(cal.getTimeInMillis()), new StringToTime("tomorrow 5PM", now));

    cal.set(Calendar.DATE, cal.get(Calendar.DATE) - 2);
    assertEquals(new Date(cal.getTimeInMillis()), new StringToTime("yesterday 5PM", now));
    assertEquals(new StringToTime("yesterday evening", now),
        new StringToTime("yesterday 5PM", now));
  }

  @Test
  public void testStaticMethods() {
    Date now = now();

    // timestamp
    Long time = (Long) StringToTime.time("now", now);
    assertEquals(new Date(now.getTime()), new Date(time));

    // calendar
    Calendar cal = (Calendar) StringToTime.cal("now", now);
    assertEquals(new Date(now.getTime()), new Date(cal.getTimeInMillis()));

    // date
    Date date = (Date) StringToTime.date("now", now);
    assertEquals(new Date(now.getTime()), date);
  }


  @Test
  public void testNow() {
    Date now = now();
    assertEquals(new Date(now.getTime()), new StringToTime("now", now));
  }

  @Test
  public void testToday() {
    Date now = now();
    assertEquals(new StringToTime("00:00:00.000", now), new StringToTime("today", now));
  }

  @Test
  public void testThisMorning() {
    Date now = now();
    assertEquals(new StringToTime("07:00:00.000", now), new StringToTime("this morning", now));
    assertEquals(new StringToTime("morning", now), new StringToTime("this morning", now));
  }

  @Test
  public void testNoon() {
    Date now = now();
    assertEquals(new StringToTime("12:00:00.000", now), new StringToTime("noon", now));
  }

  @Test
  public void testThisAfternoon() {
    Date now = now();
    assertEquals(new StringToTime("13:00:00.000", now), new StringToTime("this afternoon", now));
    assertEquals(new StringToTime("afternoon", now), new StringToTime("this afternoon", now));
  }

  @Test
  public void testThisEvening() {
    Date now = now();
    assertEquals(new StringToTime("17:00:00.000", now), new StringToTime("this evening", now));
    assertEquals(new StringToTime("evening", now), new StringToTime("this evening", now));
  }

  @Test
  public void testTonight() {
    Date now = now();
    assertEquals(StringToTime.time("20:00:00.000", now), StringToTime.time("tonight", now));
  }

  @Test
  public void testIncrements() {
    Date now = new Date(0);

    Calendar cal = Calendar.getInstance();
    cal.setTime(now);
    cal.set(Calendar.HOUR_OF_DAY, cal.get(Calendar.HOUR_OF_DAY) + 1);
    assertEquals(cal.getTimeInMillis(), StringToTime.time("+1 hour", now));

    cal.setTime(now);
    cal.set(Calendar.WEEK_OF_YEAR, cal.get(Calendar.WEEK_OF_YEAR) + 52);
    assertEquals(cal.getTimeInMillis(), StringToTime.time("+52 weeks", now));

    assertEquals(new StringToTime("1 year", now), new StringToTime("+1 year", now));

    assertEquals(new StringToTime("+1 year", now), new StringToTime("+12 months", now));

    assertEquals(new StringToTime("+1 year 6 months", now), new StringToTime("+18 months", now));

    assertEquals(new StringToTime("12 months 1 day 60 seconds", now),
        new StringToTime("1 year 24 hours 1 minute", now));
  }

  @Test
  public void testDecrements() {
    Date now = now();

    Calendar cal = Calendar.getInstance();
    cal.setTime(now);
    cal.set(Calendar.HOUR_OF_DAY, cal.get(Calendar.HOUR_OF_DAY) - 1);
    assertEquals(new Date(cal.getTimeInMillis()), new StringToTime("-1 hour", now));
  }

  @Test
  public void testTomorrow() {
    Date now = now();
    Calendar cal = Calendar.getInstance();
    cal.setTime(now);
    cal.set(Calendar.DATE, cal.get(Calendar.DATE) + 1);
    assertEquals(new Date(cal.getTimeInMillis()), new StringToTime("tomorrow", now));
    assertEquals(new StringToTime("now +24 hours", now), new StringToTime("tomorrow", now));
  }

  @Test
  public void testTomorrowMorning() {
    Date now = now();
    assertEquals(new StringToTime("this morning +24 hours", now),
        new StringToTime("tomorrow morning", now));
  }

  @Test
  public void testTomorrowNoon() {
    Date now = now();
    assertEquals(new StringToTime("noon +24 hours", now), new StringToTime("tomorrow noon", now));
    assertEquals(new StringToTime("noon +24 hours", now), new StringToTime("noon tomorrow", now));
  }

  @Test
  public void testTomorrowAfternoon() {
    Date now = now();
    assertEquals(new StringToTime("this afternoon +24 hours", now),
        new StringToTime("tomorrow afternoon", now));
  }

  @Test
  public void testTomorrowEvening() {
    Date now = now();
    assertEquals(new StringToTime("this evening +24 hours", now),
        new StringToTime("tomorrow evening", now));
  }

  @Test
  public void testTomorrowNight() {
    Date now = now();
    assertEquals(new StringToTime("tonight +24 hours", now),
        new StringToTime("tomorrow night", now));
  }

  // e.g., October 26, 1981, or Oct 26, 1981, or 26 October 1981, or 26 Oct 1981, or 26 Oct 81
  @Test
  public void testLongHand() throws Exception {
    assertEquals(new SimpleDateFormat("M/d/y").parse("10/26/1981"),
        new StringToTime("October 26, 1981"));
    assertEquals(new SimpleDateFormat("M/d/y").parse("10/26/1981"),
        new StringToTime("Oct 26, 1981"));

    assertEquals(new SimpleDateFormat("M/d/y").parse("10/26/1981"),
        new StringToTime("26 October 1981"));
    assertEquals(new SimpleDateFormat("M/d/y").parse("10/26/1981"),
        new StringToTime("October 26, 1981"));
    assertEquals(new SimpleDateFormat("M/d/y").parse("10/26/1981"),
        new StringToTime("October 26 1981"));
    assertEquals(new SimpleDateFormat("M/y").parse("10/1981"), new StringToTime("October 1981"));
    assertEquals(new SimpleDateFormat("M/d/y").parse("10/26/1981"),
        new StringToTime("26 Oct 1981"));
    assertEquals(new SimpleDateFormat("M/d/y").parse("10/26/1981"), new StringToTime("26 Oct 81"));

    assertEquals(new SimpleDateFormat("M/d/y").parse("10/26/1981"),
        new StringToTime("26 october 1981"));
    assertEquals(new SimpleDateFormat("M/d/y").parse("10/26/1981"),
        new StringToTime("26 oct 1981"));
    assertEquals(new SimpleDateFormat("M/d/y").parse("10/26/1981"), new StringToTime("26 oct 81"));

    assertEquals(new SimpleDateFormat("M/d/y").parse("1/1/2000"), new StringToTime("1 Jan 2000"));
    assertEquals(new SimpleDateFormat("M/d/y").parse("1/1/2000"), new StringToTime("1 Jan 00"));

    assertEquals(new SimpleDateFormat("M/d/y").parse("1/1/2000"), new StringToTime("1 jan 2000"));
    assertEquals(new SimpleDateFormat("M/d/y").parse("1/1/2000"), new StringToTime("1 jan 00"));
  }

  // e.g., 10/26/1981 or 10/26/81
  @Test
  public void testWithSlashesMonthFirst() throws Exception {
    assertEquals(new SimpleDateFormat("M/d/y").parse("10/26/1981"), new StringToTime("10/26/1981"));
    assertEquals(new SimpleDateFormat("M/d/y").parse("10/26/1981"), new StringToTime("10/26/81"));
  }

  // e.g., 1981/10/26
  @Test
  public void testWithSlashesYearFirst() throws Exception {
    assertEquals(new SimpleDateFormat("M/d/y").parse("10/26/1981"), new StringToTime("1981/10/26"));
  }

  // e.g., 19811026
  @Test
  public void testYearMonthDay() throws Exception {
    assertEquals(new SimpleDateFormat("M/d/y").parse("10/26/1981"), new StringToTime("19811026"));
  }

  // e.g., 1981-10
  @Test
  public void testYearMonth() throws Exception {
    assertEquals(new SimpleDateFormat("M/y").parse("10/1981"), new StringToTime("1981-10"));
  }

  // e.g., October 26 and Oct 26
  @Test
  public void testMonthAndDate() throws Exception {
    Date now = now();
    Calendar cal = Calendar.getInstance();
    cal.setTime(now);
    cal.set(Calendar.MONTH, Calendar.OCTOBER);
    cal.set(Calendar.DATE, 26);
    assertEquals(new Date(cal.getTimeInMillis()), new StringToTime("October 26", now));
    assertEquals(new StringToTime("Oct 26", now), new StringToTime("October 26", now));
  }

  // e.g., 10/26
  @Ignore
  @Test
  public void testWithSlashesMonthAndDate() throws Exception {
    Date now = new Date();
    Calendar cal = Calendar.getInstance();
    cal.setTime(now);
    cal.set(Calendar.MONTH, Calendar.OCTOBER);
    cal.set(Calendar.DATE, 26);
    assertEquals(new Date(cal.getTimeInMillis()), new StringToTime("10/26", now));
  }

  // e.g., October or Oct
  @Test
  public void testMonth() throws Exception {
    Date now = now();

    assertEquals(new StringToTime("October", now), new StringToTime("Oct", now));

    Calendar cal = Calendar.getInstance();
    cal.setTime(now);

    // it should be this year
    assertEquals(cal.get(Calendar.YEAR),
        new StringToTime("January", now).getCal().get(Calendar.YEAR));
    assertEquals(cal.get(Calendar.YEAR),
        new StringToTime("December", now).getCal().get(Calendar.YEAR));
  }

  @Test
  public void testDayOfWeek() throws Exception {
    Date now = now();
    assertEquals(StringToTime.date("Friday", now), StringToTime.date("Fri", now));

    Calendar cal = Calendar.getInstance();
    cal.setTime(now);

    // if today's day of the week is greater than or equal to our test day of the week (Wednesday)
      if (cal.get(Calendar.DAY_OF_WEEK)
          >= 3) // then the day of the week on the date returned should be next week
      {
          assertEquals(cal.get(Calendar.WEEK_OF_YEAR) + 1,
              new StringToTime("Wednesday", now).getCal().get(Calendar.WEEK_OF_YEAR));
      } else // otherwise, it should be this year
      {
          assertEquals(cal.get(Calendar.WEEK_OF_YEAR),
              new StringToTime("Wednesday", now).getCal().get(Calendar.WEEK_OF_YEAR));
      }
  }

  @Test
  public void testNext() {
    Date now = now();
    assertEquals(new StringToTime("next January 15", now), new StringToTime("Jan 15", now));
    assertEquals(new StringToTime("next Dec", now), new StringToTime("December", now));
    assertEquals(new StringToTime("next Sunday", now), new StringToTime("Sun", now));
    assertEquals(new StringToTime("next Sat", now), new StringToTime("Saturday", now));
  }

  @Test
  public void testLast() {
    Date now = now();
    assertEquals(new StringToTime("last January 15", now), new StringToTime("Jan 15 -1 year", now));
    assertEquals(new StringToTime("last Dec", now), new StringToTime("December -1 year", now));
    assertEquals(new StringToTime("last Sunday", now), new StringToTime("Sun -1 week", now));
    assertEquals(new StringToTime("last Sat", now), new StringToTime("Saturday -1 week", now));
  }

  @Test
  public void testRelativeDate() throws Exception {
    // "2008-07-01T22:35:17.03+08:00"
    final Object date1 = StringToTime.date("22 February 1735 +11 day");
    final Object date2 = StringToTime.date("22 February 1735+11 day");
    assertThat(date1).isInstanceOf(Date.class);
    assertThat(date2).isInstanceOf(Date.class);
    // explicit pattern and locale: SimpleDateFormat.getInstance() output depends on the JVM default locale
    final SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT);
    assertThat(format.format(date1)).isEqualTo("1735-03-05 00:00");
    assertThat(format.format(date2)).isEqualTo("1735-03-05 00:00");
    //assertThat(((Date) date1).toString()).isEqualTo("Sat Mar 05 00:00:00 CET 1735");
    //assertThat(((Date) date2).toString()).isEqualTo("Sat Mar 05 00:00:00 CET 1735");
    assertThat((Date) date1).isEqualTo((Date) date2);
  }

  @Test
  public void testWiktionaryTimeStamp() throws Exception {
    final Object date = StringToTime.date("2002-12-18T04:19:52");
    assertThat(date).isInstanceOf(Date.class);
  }

  @Test
  public void testCircaDate() throws Exception {
    final Object date = StringToTime.date("c. 1380s");
    assertThat(date).isInstanceOf(Date.class);
    Date d = (Date) date;
    Calendar ref = Calendar.getInstance();
    ref.setTime(d);
    assertThat(ref.get(Calendar.YEAR)).isEqualTo(1380);
  }

  @Test
  public void testWitionaryDate1() throws Exception {
    // 1 Nov 2017, 18:00:53
    // '20 Sept 2001, 17:44:53'
    //Timestamp '1 April 2001, 12:05:40' could not be parsed;
    //Timestamp '11/19, 2015' could not be parsed;
    //Timestamp '15-Jul-83' could not be parsed;
    //'1997, March 14'
    //Timestamp 'Apr. 29, 2015'
    // 20 Sept 2001

    Object date = StringToTime.date("20 Sept 2001, 17:44:53");
    assertThat(date).isInstanceOf(Date.class);
    Date d = (Date) date;
    Calendar ref = Calendar.getInstance();
    ref.setTime(d);
    assertThat(ref.get(Calendar.YEAR)).isEqualTo(2001);

    date = StringToTime.date("1 Nov 2017, 18:00:53");
    assertThat(date).isInstanceOf(Date.class);
    d = (Date) date;
    ref = Calendar.getInstance();
    ref.setTime(d);
    assertThat(ref.get(Calendar.YEAR)).isEqualTo(2017);

    date = StringToTime.date("1 April 2001, 12:05:40");
    assertThat(date).isInstanceOf(Date.class);
    d = (Date) date;
    ref = Calendar.getInstance();
    ref.setTime(d);
    assertThat(ref.get(Calendar.YEAR)).isEqualTo(2001);
  }

  @Ignore @Test
  public void testWitionaryDate2() throws Exception {
    // 1 Nov 2017, 18:00:53
    // '20 Sept 2001, 17:44:53'
    //Timestamp '1 April 2001, 12:05:40' could not be parsed;
    //Timestamp '11/19, 2015' could not be parsed;
    //Timestamp '15-Jul-83' could not be parsed;
    //'1997, March 14'
    //Timestamp 'Apr. 29, 2015'
    // 20 Sept 2001

    Object date = StringToTime.date("11/19, 2015");
    assertThat(date).isInstanceOf(Date.class);
    Date d = (Date) date;
    Calendar ref = Calendar.getInstance();
    ref.setTime(d);
    assertThat(ref.get(Calendar.YEAR)).isEqualTo(2015);
  }

  @Test
  public void testWitionaryDate3() throws Exception {
    // 1 Nov 2017, 18:00:53
    // '20 Sept 2001, 17:44:53'
    //Timestamp '1 April 2001, 12:05:40' could not be parsed;
    //Timestamp '11/19, 2015' could not be parsed;
    //Timestamp '15-Jul-83' could not be parsed;
    //'1997, March 14'
    //Timestamp 'Apr. 29, 2015'
    // 20 Sept 2001

    Object date = StringToTime.date("15-Jul-83");
    assertThat(date).isInstanceOf(Date.class);
    Date d = (Date) date;
    Calendar ref = Calendar.getInstance();
    ref.setTime(d);
    assertThat(ref.get(Calendar.YEAR)).isEqualTo(1983);
  }

  @Test
  public void testWitionaryDate4() throws Exception {
    // 17.10.1836

    Object date = StringToTime.date("17.10.1836");
    assertThat(date).isInstanceOf(Date.class);
    Date d = (Date) date;
    Calendar ref = Calendar.getInstance();
    ref.setTime(d);
    assertThat(ref.get(Calendar.YEAR)).isEqualTo(1836);
    assertThat(ref.get(Calendar.MONTH)).isEqualTo(Calendar.OCTOBER);
    assertThat(ref.get(Calendar.DAY_OF_MONTH)).isEqualTo(17);
  }

  @Test
  public void testWitionaryDate5() throws Exception {
    // 17.10.1836

    Object date = StringToTime.date("January 1875");
    assertThat(date).isInstanceOf(Date.class);
    Date d = (Date) date;
    Calendar ref = Calendar.getInstance();
    ref.setTime(d);
    assertThat(ref.get(Calendar.YEAR)).isEqualTo(1875);
    assertThat(ref.get(Calendar.MONTH)).isEqualTo(Calendar.JANUARY);
  }

  /**
   * Dates found in Wiktionary quotation templates, accepted by MediaWiki (PHP DateTime, checked
   * with {{#time:}} on en.wiktionary), with the date MediaWiki parses them to.
   */
  @Test
  public void testWiktionaryDatesAcceptedByMediaWiki() {
    String[][] cases = {
        // abbreviated month with a period
        {"Nov. 2, 1999", "1999-11-02"}, {"Dec. 20, 2025", "2025-12-20"}, {"Nov. 2 1999", "1999-11-02"},
        {"Oct. 16 1843", "1843-10-16"}, {"29 Aug. 2011", "2011-08-29"}, {"7 Jan. 2010", "2010-01-07"},
        {"17 jan. 2014", "2014-01-17"}, {"Sept. 10 2012", "2012-09-10"}, {"27 Sept. 1893", "1893-09-27"},
        {"Nov. 1912", "1912-11-01"}, {"Nov.12, 1996", "1996-11-12"}, {"Dec. 9, 2024.", "2024-12-09"},
        // ordinal suffixes
        {"29th June 2010", "2010-06-29"}, {"1st November 2020", "2020-11-01"}, {"31st Dec 2025", "2025-12-31"},
        {"Aug 10th 2000", "2000-08-10"}, {"July 1st 2002", "2002-07-01"}, {"September 22nd 2012", "2012-09-22"},
        {"July 23rd 2015", "2015-07-23"}, {"July 21st, 2021", "2021-07-21"},
        // leading day of week
        {"Tue 23 Sep 2025", "2025-09-23"}, {"Tuesday, July 13, 1920", "1920-07-13"},
        {"Mon 30 Jun 2025", "2025-06-30"},
        // spacing and punctuation
        {"17 Sept  2024", "2024-09-17"}, {"30  Apr 77", "1977-04-30"}, {"October 30,2014", "2014-10-30"},
        {"May 9,2017", "2017-05-09"}, {"October 19. 2019", "2019-10-19"}, {"27. November 1844", "1844-11-27"},
        {"May14, 2024", "2024-05-14"}, {"January20, 2010", "2010-01-20"}, {"Nov11 2026", "2026-11-11"},
        {"July1975", "1975-07-01"},
        // non-breaking space: MediaWiki misreads it, the sensible reading is kept
        {"17 Sept 2024", "2024-09-17"},
        // year-month-day with a month name, day-month-year with hyphens, short year-month
        {"2022-Aug-24", "2022-08-24"}, {"2022-July-01", "2022-07-01"}, {"8-Mar-87", "1987-03-08"},
        {"28-Feb-2013.", "2013-02-28"}, {"Wed, 14-Nov-84", "1984-11-14"}, {"1992-1", "1992-01-01"},
        // MediaWiki reads the year as a time of the current year here; the sensible reading is kept
        {"18 December, 2018", "2018-12-18"}, {"3 May, 2008", "2008-05-03"},
        // with a time
        {"16:28, 11 August 2023 (UTC)", "2023-08-11 16:28"}, {"09:48, 17 February 2024 (UTC)", "2024-02-17 09:48"},
        {"1 Jan 2020 12:00", "2020-01-01 12:00"}, {"Jan 1, 2020, 12:00", "2020-01-01 12:00"},
        {"Sat, 22 Sep 2001 22:12:03 GMT", "2001-09-22 22:12"},
    };
    java.util.List<String> failures = new java.util.ArrayList<>();
    for (String[] c : cases) {
      Object date = StringToTime.date(c[0], now());
      String pattern = c[1].length() > 10 ? "yyyy-MM-dd HH:mm" : "yyyy-MM-dd";
      String actual = date instanceof Date ? new SimpleDateFormat(pattern).format((Date) date) : "unparsed";
      if (!c[1].equals(actual)) {
        failures.add("'" + c[0] + "' -> " + actual + " (expected " + c[1] + ")");
      }
    }
    assertThat(failures).isEmpty();
  }

  private Date now() {
    return new Date(0);
  }
}
