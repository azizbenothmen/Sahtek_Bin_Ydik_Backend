package com.grpc.grpc_telemetry;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Component;

import tn.smarthealth.telemetry.Alert;
import tn.smarthealth.telemetry.Severity;
import tn.smarthealth.telemetry.VitalSign;

/**
 regles des seuils cliniques : une mesure genere 0 1 ou plusieurs alertes
 */
@Component
public class ThresholdRules {

	private final AtomicInteger alertSeq = new AtomicInteger(0);

	public List<Alert> evaluate(VitalSign vital) {
		List<Alert> alerts = new ArrayList<>();

		// frequence cardiaque normale 50-120 bpm
		if (vital.getHeartRate() >= 130) {
			add(alerts, vital, "TACHYCARDIE", Severity.CRITICAL,
					"Fréquence cardiaque critique : " + vital.getHeartRate() + " bpm");
		} else if (vital.getHeartRate() >= 120) {
			add(alerts, vital, "TACHYCARDIE", Severity.WARNING,
					"Fréquence cardiaque élevée : " + vital.getHeartRate() + " bpm");
		} else if (vital.getHeartRate() > 0 && vital.getHeartRate() <= 45) {
			add(alerts, vital, "BRADYCARDIE", Severity.CRITICAL,
					"Fréquence cardiaque très basse : " + vital.getHeartRate() + " bpm");
		}

		// SpO2 normale >= 95 %
		if (vital.getSpo2() > 0 && vital.getSpo2() < 90) {
			add(alerts, vital, "HYPOXIE", Severity.CRITICAL,
					"Saturation en oxygène critique : " + vital.getSpo2() + " %");
		} else if (vital.getSpo2() < 95) {
			add(alerts, vital, "DESATURATION", Severity.WARNING,
					"Saturation en oxygène basse : " + vital.getSpo2() + " %");
		}

		// temprature normale 36-38 °C
		if (vital.getTemperature() >= 39.5) {
			add(alerts, vital, "HYPERTHERMIE", Severity.CRITICAL,
					"Température critique : " + vital.getTemperature() + " °C");
		} else if (vital.getTemperature() >= 38.0) {
			add(alerts, vital, "FIEVRE", Severity.WARNING,
					"Fièvre : " + vital.getTemperature() + " °C");
		}

		return alerts;
	}

	private void add(List<Alert> alerts, VitalSign vital, String type, Severity severity, String message) {
		alerts.add(Alert.newBuilder()
				.setAlertId("A-" + alertSeq.incrementAndGet())
				.setPatientId(vital.getPatientId())
				.setSeverity(severity)
				.setType(type)
				.setMessage(message)
				.setTrigger(vital)
				.setTimestamp(vital.getTimestamp())
				.build());
	}
}
