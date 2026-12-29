# Security policy

## Report a problem privately

Email [yangdev89@gmail.com](mailto:yangdev89@gmail.com) with **[Spark security]** in the subject. Please keep security reports out of public issues, discussions and pull requests until maintainers have reviewed them.

Use this channel for unexpected motion, a failed stop, exposure of personal data or credentials, and concerns about a download or the browser flasher. For ordinary bugs, use the [issue forms](https://github.com/AYproject/XIAO-Robot-Lab/issues/new/choose).

- If a robot behaves unexpectedly, stop using it and disconnect motor power when safe. You do not need to recreate dangerous motion to file a report.
- If a token may have been exposed, revoke it with its provider. Never send a working key, a signing file, a full device log, voice recordings or camera frames.
- Include the app version or commit, phone and OS, board and firmware if applicable, the impact, and the safest steps you already observed. A short redacted event sequence is enough.

## Versions and follow-up

Reports are welcome for the latest [published build](https://github.com/AYproject/XIAO-Robot-Lab/releases/latest), the default branch, and the [web flasher](https://ayproject.github.io/XIAO-Robot-Lab/). For older versions, include the exact build. Fixes are tracked on the default branch. Backports are not guaranteed.

Maintainers can follow up by email to clarify impact, coordinate a fix and discuss disclosure. See [data flows and diagnostic logs](./docs/PRIVACY.md) before sharing evidence.

## 中文

如遇异常运动、急停失效、隐私或密钥暴露、安装包或烧录器异常，请私下发邮件到 [yangdev89@gmail.com](mailto:yangdev89@gmail.com)，标题加上 **[Spark security]**。请勿公开提交细节。说明版本、设备和已观察到的现象即可，无需重现危险动作。请勿发送密钥、签名文件、原始日志、录音或照片。怀疑密钥泄露时，请先在服务商处撤销密钥。[查看数据与日志说明](./docs/PRIVACY.md#zh)。
