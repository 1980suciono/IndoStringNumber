package com.indolibs.libs;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.regex.Pattern;

public class IndoStringNumber {

	private final String[] indexVal;
	private String[] indexSeparator;
	private char decimalSeparator = ',';
	private char groupSeparator = '.';

	public IndoStringNumber() {
		indexVal = new String[]{
			"nol ", "satu ", "dua ", "tiga ", "empat ",
			"lima ", "enam ", "tujuh ", "delapan ", "sembilan "
		};

		indexSeparator = new String[]{
			"", "ribu ", "juta ", "miliar ", "triliun "
		};
	}
	
	public IndoStringNumber(String[] indexSeparator) {
		this();
		if (indexSeparator != null && indexSeparator.length > 0) {
			this.indexSeparator = indexSeparator;
		}
	}
	
	public IndoStringNumber useDecimalSeparator(char decimalSeparator){
		if (decimalSeparator != '.' && decimalSeparator != ',') {
			throw new IllegalArgumentException("decimalSeparator harus di '.' atau ','");
		}
		this.decimalSeparator=decimalSeparator;
		this.groupSeparator = (decimalSeparator == '.') ? ',' : '.';
		return this;
	}
	
	public double parseToJavaDouble(String strValue, char localeDecimalSeparator) {
		String normalized = toNormalizedDecimalString(strValue, localeDecimalSeparator);
		return new BigDecimal(normalized).doubleValue();
	}
	
	public double parseToJavaDouble(String strValue){
		return parseToJavaDouble(strValue,decimalSeparator);
	}
	
	public String formatToLocaleString(String strValue, int commaDigit) {
		return formatToLocaleString(strValue,decimalSeparator,commaDigit);
	}
	
	public String formatToLocaleString(String strValue) {
		return formatToLocaleString(strValue,decimalSeparator,2);
	}
	
	public String formatToLocaleString(String strValue, char localeDecimalSeparator, int commaDigit) {
		if (commaDigit < 0 || commaDigit > 20) {
			throw new IllegalArgumentException("commaDigit harus di antara 0 sampai 20");
		}
		
		String normalized = toNormalizedDecimalString(strValue, localeDecimalSeparator);
		BigDecimal number = new BigDecimal(normalized);

		StringBuilder pattern = new StringBuilder("#,##0");
		if (commaDigit > 0) {
			pattern.append(".");
			for (int i = 0; i < commaDigit; i++) {
				pattern.append("0");
			}
		}

		DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(new Locale("id", "ID"));
		DecimalFormat formatter = new DecimalFormat(pattern.toString(), symbols);
		return formatter.format(number);
	}

	public String spellingNumbers(String stringNumber, boolean comma) {
		if (stringNumber == null || stringNumber.trim().isEmpty()) {
			return "error";
		}

		String[] arrByDec = stringNumber.trim().split(Pattern.quote(String.valueOf(decimalSeparator)), 2);
		if (!isNumeric(arrByDec[0])) {
			return "error";
		}
		if (arrByDec.length > 1 && !isUnsignedDigits(arrByDec[1])) {
			return "error";
		}

		StringBuilder sb = new StringBuilder();
		BigInteger intBig = new BigInteger(arrByDec[0]);
		if (intBig.signum() < 0) {
			sb.append("minus ");
		}

		String strValue = intBig.abs().toString();
		String[] arrByGroup = appendGroupSparator(strValue).split(Pattern.quote(String.valueOf(groupSeparator)));
		int arrByGroupLength = arrByGroup.length;

		for (int j = 0; j < arrByGroup.length; j++) {
			String groupStr = arrByGroup[j];
			int groupNum = Integer.parseInt(groupStr);
			char[] group = groupStr.toCharArray();
			int groupLength = group.length;
			boolean flag = false;

			for (int i = 0; i < groupLength; i++) {
				int groupValue = Character.getNumericValue(group[i]);

				if (groupLength == 3 || groupLength == 2) {
					if (groupValue > 0) {
						if (i == 0 && groupLength == 3) {
							sb.append(groupValue == 1 ? "se" : indexVal[groupValue]);
							sb.append("ratus ");
						} else if ((i == 1 && groupLength == 3) || (i == 0 && groupLength == 2)) {
							if (groupValue == 1) {
								flag = true;
							} else {
								sb.append(indexVal[groupValue]);
								sb.append("puluh ");
							}
						} else {
							if (flag) {
								sb.append(groupValue == 1 ? "sebelas " : indexVal[groupValue] + "belas ");
								flag = false;
							} else {
								sb.append(indexVal[groupValue]);
							}
						}
					} else if (flag) {
						sb.append("sepuluh ");
						flag = false;
					}
				} else if (groupLength == 1) {
					if (groupValue > 0) {
						int scaleIndex = arrByGroupLength - 1;
						if (groupValue == 1 && scaleIndex == 1) {
							sb.append("se");
						} else {
							sb.append(indexVal[groupValue]);
						}
					} else if (arrByGroup.length == 1) {
						sb.append(indexVal[groupValue]);
					}
				}
			}

			int sprt = arrByGroupLength--;
			if (groupNum > 0) {
				if (sprt <= indexSeparator.length) {
					sb.append(indexSeparator[sprt - 1]);
				} else {
					sb.append("SEP ");
				}
			}
		}

		if (comma && arrByDec.length > 1) {
			String decStr = arrByDec[1];
			boolean hasNonZero = decStr.chars().anyMatch(ch -> ch != '0');
			if (hasNonZero) {
				sb.append("koma ");
				for (int i = 0; i < decStr.length(); i++) {
					int digit = Character.getNumericValue(decStr.charAt(i));
					sb.append(indexVal[digit]);
				}
			}
		}

		return sb.toString().trim().replaceAll("\\s+", " ");
	}

	private String toNormalizedDecimalString(String strValue, char localeDecimalSeparator) {
		if (strValue == null || strValue.trim().isEmpty()) {
			throw new IllegalArgumentException("Input angka kosong");
		}

		String trimmed = strValue.trim();
		boolean isNegative = trimmed.startsWith("-");

		String[] arrByDec = trimmed.split(Pattern.quote(String.valueOf(localeDecimalSeparator)), 2);

		String intPart = arrByDec[0].replaceAll("\\D", "");
		if (intPart.isEmpty()) {
			intPart = "0";
		}

		StringBuilder sb = new StringBuilder();
		if (isNegative) {
			sb.append("-");
		}
		sb.append(intPart);

		if (arrByDec.length > 1) {
			String decPart = arrByDec[1].replaceAll("\\D", "");
			if (!decPart.isEmpty()) {
				sb.append(".").append(decPart);
			}
		}

		return sb.toString();
	}

	private String appendGroupSparator(String strValue) {
		StringBuilder sb = new StringBuilder();
		int panjang = strValue.length();
		for (int i = 0; i < panjang; i++) {
			if (i > 0 && (panjang - i) % 3 == 0) {
				sb.append(groupSeparator);
			}
			sb.append(strValue.charAt(i));
		}
		return sb.toString();
	}

	private boolean isNumeric(String str) {
		if (str == null || str.isEmpty()) return false;
		int start = (str.startsWith("-") || str.startsWith("+")) ? 1 : 0;
		if (start == str.length()) return false;
		for (int i = start; i < str.length(); i++) {
			if (!Character.isDigit(str.charAt(i))) return false;
		}
		return true;
	}

	private boolean isUnsignedDigits(String str) {
		if (str == null || str.isEmpty()) return false;
		for (int i = 0; i < str.length(); i++) {
			if (!Character.isDigit(str.charAt(i))) return false;
		}
		return true;
	}
}