# 检查：真实引擎冷/热倍率测量

- `python3 scripts/acceptance/run_case.py A37` → 通过（6 项检查全绿）。
  证据：`docs/acceptance/evidence/A37/result.json`。
- `./gradlew check` 绿；`python3 scripts/verify_public_api.py` 与基线一致（140 行）。
- 复跑前置：`python3 scripts/gen_models.py && python3 scripts/gen_real_models.py`，
  服务端 `python3 scripts/mock_server.py --models models --port 8080 --log docs/acceptance/evidence/logs/server.jsonl`。
- 数据：`docs/engine_measurement_v0.1.0.md`。
