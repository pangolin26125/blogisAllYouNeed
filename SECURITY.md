# Security Policy

## Reporting a vulnerability

Please do not disclose suspected vulnerabilities in a public issue.

Use GitHub's **Report a vulnerability** feature in the repository Security tab. Include the affected version, reproduction steps, impact, and any suggested mitigation. Please avoid including real credentials or personal data in the report.

## Deployment guidance

- Keep database, Redis, JWT, and object-storage credentials outside the repository.
- Use a unique JWT secret and a strong bootstrap administrator password in every environment.
- Disable `BOOTSTRAP_ADMIN_ENABLED` immediately after the administrator account is created.
- Keep Java, Node.js, Maven, npm dependencies, MySQL, and Redis patched.
- Run the service behind HTTPS and restrict access to the administration interface.
