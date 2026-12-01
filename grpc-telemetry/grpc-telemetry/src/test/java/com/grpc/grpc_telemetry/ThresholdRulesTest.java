package com.grpc.grpc_telemetry;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import tn.smarthealth.telemetry.Alert;
import tn.smarthealth.telemetry.Severity;
import tn.smarthealth.telemetry.VitalSign;

class ThresholdRulesTest {

	private final ThresholdRules rules = new ThresholdRules();

	private static VitalSign vital(int hr, int spo2, double temp) {
		return VitalSign.newBuilder()
				.setPatientId("P-0001")
				.setHeartRate(hr)
				.setSpo2(spo2)
				.setTemperature(temp)
				.setTimestamp("2026-11-25T10:30:00Z")
				.build();
	}

	@Test
	void mesureNominale_neDeclencheAucuneAlerte() {
		List<Alert> alerts = rules.evaluate(vital(75, 98, 37.0));
		assertThat(alerts).isEmpty();
	}

	@Test
	void tachycardie_severe_declencheAlerteCritique() {
		List<Alert> alerts = rules.evaluate(vital(145, 98, 37.0));
		assertThat(alerts).hasSize(1);
		assertThat(alerts.get(0).getType()).isEqualTo("TACHYCARDIE");
		assertThat(alerts.get(0).getSeverity()).isEqualTo(Severity.CRITICAL);
	}

	@Test
	void hypoxie_et_fievre_declenchentDeuxAlertes() {
		List<Alert> alerts = rules.evaluate(vital(75, 85, 38.5));
		assertThat(alerts).hasSize(2);
		assertThat(alerts).extracting(Alert::getType).containsExactlyInAnyOrder("HYPOXIE", "FIEVRE");
	}

	@Test
	void bradycardie_declencheAlerteCritique() {
		List<Alert> alerts = rules.evaluate(vital(40, 97, 36.8));
		assertThat(alerts).hasSize(1);
		assertThat(alerts.get(0).getType()).isEqualTo("BRADYCARDIE");
	}
}
