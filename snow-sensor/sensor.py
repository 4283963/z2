import requests
import random
import time
import json
import sys
from datetime import datetime

SENSOR_IDS = [f"R{i:03d}" for i in range(1, 21)]
PRESSURE_THRESHOLD = 200
TILT_THRESHOLD = 15

BASE_URL = "http://localhost:8080/api/sensor"

PRESSURE_BASE = {sid: random.uniform(20, 80) for sid in SENSOR_IDS}
TILT_BASE = {sid: random.uniform(0, 5) for sid in SENSOR_IDS}


def simulate_reading(sensor_id):
    base_p = PRESSURE_BASE[sensor_id]
    base_t = TILT_BASE[sensor_id]

    snow_event = random.random() < 0.08

    if snow_event:
        pressure = base_p + random.uniform(60, 180)
        tilt = base_t + random.uniform(2, 12)
        if random.random() < 0.3:
            tilt = -tilt
    else:
        pressure = base_p + random.gauss(0, 15)
        tilt = base_t + random.gauss(0, 2)
        if random.random() < 0.15:
            tilt = -tilt

    pressure = max(10.0, pressure)

    is_alert_pressure = pressure >= PRESSURE_THRESHOLD
    is_alert_tilt = abs(tilt) >= TILT_THRESHOLD

    return {
        "sensorId": sensor_id,
        "pressure": round(pressure, 2),
        "tilt": round(tilt, 2),
        "alertPressure": is_alert_pressure,
        "alertTilt": is_alert_tilt,
        "timestamp": datetime.now().isoformat()
    }


def send_reading(data):
    try:
        resp = requests.post(f"{BASE_URL}/reading", json=data, timeout=5)
        if resp.status_code == 200:
            print(f"[{data['sensorId']}] 压力={data['pressure']}kg/m² 倾斜={data['tilt']}°  "
                  f"{'⚠压力报警!' if data['alertPressure'] else ''}"
                  f"{'⚠倾斜报警!' if data['alertTilt'] else ''}")
        else:
            print(f"[{data['sensorId']}] 发送失败 HTTP {resp.status_code}")
    except requests.exceptions.ConnectionError:
        print(f"[{data['sensorId']}] 无法连接到服务器，等待重连...")
    except Exception as e:
        print(f"[{data['sensorId']}] 发送异常: {e}")


def main():
    print("=" * 50)
    print("  阳光房顶棚积雪监测传感器模拟器")
    print(f"  传感器数量: {len(SENSOR_IDS)}")
    print(f"  压力阈值: {PRESSURE_THRESHOLD} kg/m²")
    print(f"  倾斜阈值: {TILT_THRESHOLD}°")
    print(f"  上报地址: {BASE_URL}")
    print("=" * 50)

    interval = 300
    if len(sys.argv) > 1:
        try:
            interval = float(sys.argv[1])
        except ValueError:
            pass

    print(f"  上报间隔: {interval} 秒 ({interval / 60:.1f} 分钟)")
    print("  启动中...\n")

    while True:
        for sid in SENSOR_IDS:
            data = simulate_reading(sid)
            send_reading(data)
            time.sleep(0.1)
        time.sleep(interval)


if __name__ == "__main__":
    main()