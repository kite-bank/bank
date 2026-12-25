package ua.kite.bank.shared;

/** Валюти банку. Усі — з двома знаками після коми (ADR-002). */
public enum Currency {

	UAH, USD, EUR;

	public static final int SCALE = 2;

}
