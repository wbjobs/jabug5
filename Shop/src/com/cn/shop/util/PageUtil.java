package com.cn.shop.util;

/**
 * Centralized pagination boundary helper.
 *
 * Every paginated query funnels its page-number math through here so that an
 * out-of-range page (too small, too large, or against an empty result set) can
 * never produce an invalid sub-range and crash the DAO. Keeping the clamping in
 * one place also lets the actions echo the SAME effective page number back to
 * the JSP, so the page shown to the user always matches the data that was
 * actually returned (no more "page 99" with an empty list).
 */
public final class PageUtil {

	private PageUtil() {
	}

	/**
	 * Total number of pages for the given row count, rounded up.
	 * Returns 0 when there are no rows (or pageSize is not positive).
	 */
	public static int maxPage(int total, int pageSize) {
		if (pageSize <= 0 || total <= 0) {
			return 0;
		}
		return (total + pageSize - 1) / pageSize;
	}

	/**
	 * Clamp a requested page number into the valid range [1, maxPage].
	 * When there is no data (maxPage &lt;= 0) the effective page is 1, so callers
	 * still render a stable "page 1 of empty list" instead of whatever page was
	 * requested (e.g. 99).
	 */
	public static int clampPage(int pageNo, int maxPage) {
		if (maxPage <= 0) {
			return 1;
		}
		if (pageNo < 1) {
			return 1;
		}
		if (pageNo > maxPage) {
			return maxPage;
		}
		return pageNo;
	}
}
