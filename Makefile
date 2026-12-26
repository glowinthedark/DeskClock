SIGNING_VARS := ANDROID_KEYSTORE ANDROID_KEYSTORE_PASSWORD ANDROID_KEY_ALIAS ANDROID_KEY_PASSWORD
OUT := build/outputs/apk

.PHONY: all debug release check-signing install-debug install-release clean

all: debug release

debug:
	./gradlew assembleDebug
	@ls $(OUT)/debug/*.apk

release: check-signing
	./gradlew assembleRelease
	@ls $(OUT)/release/*.apk

check-signing:
	@$(foreach v,$(SIGNING_VARS),test -n "$${$(v)}" || { echo "error: $(v) is not set" >&2; exit 1; };)

install-debug: debug
	adb install -r $(OUT)/debug/*.apk

install-release: release
	adb install -r $(OUT)/release/*.apk

clean:
	./gradlew clean
