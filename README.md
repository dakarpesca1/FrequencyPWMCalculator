# Frequency PWM Calculator

A project for calculating frequency and PWM-related values.

## Overview

`FrequencyPWMCalculator` is intended to help calculate PWM timing parameters, such as frequency and period, from user-provided input. PWM (Pulse Width Modulation) commonly uses frequency, duty cycle, on-time, and off-time to describe a repeating waveform.

## Key Concepts

- **Frequency (Hz)**: Number of cycles per second.
- **Period (seconds)**: Time for one complete cycle.
- **Duty cycle (%)**: Percentage of one period that the signal remains high.
- **On-time**: Duration of the high portion of one PWM cycle.
- **Off-time**: Duration of the low portion of one PWM cycle.

## Calculations

Given a frequency:

```text
Period = 1 / Frequency
```

Given a period and duty cycle:

```text
On-time  = Period × Duty cycle
Off-time = Period - On-time
```

For example, a 1 kHz signal has a period of 1 ms. At a 25% duty cycle:

```text
On-time  = 0.25 ms
Off-time = 0.75 ms
```

## Usage

The implementation has not been added to this repository yet. Usage and build instructions should be added here when the calculator code is available.

## Contributing

Contributions are welcome. If you add implementation code or change the calculator's behavior:

1. Add or update relevant tests.
2. Document any supported units and conversion behavior.
3. Include examples for common PWM frequencies and duty cycles.

## License

No license has been selected yet.
