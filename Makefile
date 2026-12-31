.PHONY: check install-skill publish-local run-sample-server dev-up dev-down

check:
	python3 scripts/check_docs.py
	python3 scripts/check_tests.py

install-skill:
	rm -rf ~/.claude/skills/mosaic ~/.claude/skills/mosaic-server ~/.claude/skills/mosaic-client ~/.claude/skills/mosaic-server-test
	cp -r skill/. ~/.claude/skills/

publish-local:
	./gradlew :mosaic-core:publishToMavenLocal :mosaic-ksp:publishToMavenLocal :mosaic-server:publishToMavenLocal :mosaic-client:publishToMavenLocal :mosaic-server-test:publishToMavenLocal publishMosaicGradlePluginToMavenLocal

run-sample-server:
	./gradlew :sample-server:run

dev-up:
	@mkdir -p build/dev-logs
	@if ! lsof -ti :5090 -sTCP:LISTEN >/dev/null 2>&1; then \
		echo "Starting sample-server on :5090..."; \
		nohup ./gradlew :sample-server:run > build/dev-logs/sample-server.log 2>&1 & \
		echo $$! > build/dev-logs/sample-server.pid; \
	fi
	@if ! lsof -ti :5080 -sTCP:LISTEN >/dev/null 2>&1; then \
		echo "Starting sample-client (web) on :5080..."; \
		nohup ./gradlew :sample-client:webApp:wasmJsBrowserDevelopmentRun --continuous > build/dev-logs/sample-client.log 2>&1 & \
		echo $$! > build/dev-logs/sample-client.pid; \
	fi
	@echo "Waiting for sample-server (:5090) and sample-client (:5080)..."
	@for i in $$(seq 1 180); do \
		if lsof -ti :5090 -sTCP:LISTEN >/dev/null 2>&1 && \
		   curl -fsS http://localhost:5080 >/dev/null 2>&1; then \
			echo "Ready: http://localhost:5080 (Sample Client) | http://localhost:5090 (Server)"; \
			exit 0; \
		fi; \
		sleep 2; \
	done; \
	echo "Timed out waiting for dev servers. Inspect build/dev-logs/*.log"; \
	exit 1

dev-down:
	@pkill -f '$(CURDIR)/gradle/wrapper/gradle-wrapper.jar :sample-server:run' 2>/dev/null || true
	@pkill -f '$(CURDIR)/gradle/wrapper/gradle-wrapper.jar :sample-client:webApp:wasmJsBrowserDevelopmentRun' 2>/dev/null || true
	@for port in 5090 5080; do \
		pids=$$(lsof -ti :$$port -sTCP:LISTEN 2>/dev/null || true); \
		if [ -n "$$pids" ]; then kill $$pids 2>/dev/null || true; fi; \
	done
	@rm -f build/dev-logs/*.pid
	@echo "Dev servers stopped."
