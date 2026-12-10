# Steps to Run This Experiment

## 1. Prerequisites

* **Java 21+** and **Maven 3.9+**
* An active **Oracle Cloud Infrastructure (OCI)** account with access to the **OCI Generative AI** service
* Your **OCI Compartment OCID** (found in the OCI Console under **Identity & Security → Compartments**)

## 2. Configure OCI Credentials

Generate an API signing key in the OCI Console (**Profile → My Profile → Tokens and keys → Add API Key**), download the private `.pem` key, and save the configuration snippet to `~/.oci/config`:

```ini
[DEFAULT]
user=ocid1.user.oc1..example
fingerprint=aa:bb:cc:dd:...
tenancy=ocid1.tenancy.oc1..example
region=us-chicago-1
key_file=~/.oci/oci_api_key.pem
```

Restrict file permissions on the config and private key:

```bash
chmod 600 ~/.oci/config ~/.oci/oci_api_key.pem
```

## 3. Export Environment Variables

Export your Compartment OCID before running Maven. You can also override the default region, profile, or config file path if needed:

```bash
export OCI_COMPARTMENT_ID="ocid1.compartment.oc1..your-compartment-id"

# Optional overrides:
# export OCI_REGION="us-chicago-1"
# export OCI_PROFILE="DEFAULT"
# export OCI_CONFIG_FILE="$HOME/.oci/config"
```

## 4. Compile the Project

From the project root directory, verify that the application and test sources compile cleanly against Spring Boot 4.2.0, Spring AI 2.1.0, and `spring-ai-starter-model-oracle:2.0.1`:

```bash
mvn clean test-compile
```

## 5. Run the Live Test

Execute `OciGenAiServiceLiveTest` to invoke the OCI Generative AI chat and embedding models and inspect the logged responses:

```bash
mvn test -Dtest=OciGenAiServiceLiveTest
```

Maven will log the generated chat response and the embedding vector dimensions to the console. Because LLM responses are nondeterministic, the exact phrasing of the chat output will vary across runs.