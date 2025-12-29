package com.telemune.bean;

import java.util.Objects;

public class MsisdnDialogKey {
	private final String msisdn;
	private final String dialogId;

	public MsisdnDialogKey(String msisdn, String dialogId) {
		this.msisdn = msisdn;
		this.dialogId = dialogId;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (!(o instanceof MsisdnDialogKey))
			return false;
		MsisdnDialogKey key = (MsisdnDialogKey) o;
		return Objects.equals(msisdn, key.msisdn) && Objects.equals(dialogId, key.dialogId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(msisdn, dialogId);
	}

	@Override
	public String toString() {
		return msisdn + "_" + dialogId;
	}
}
