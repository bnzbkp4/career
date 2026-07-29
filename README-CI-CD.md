# Cenário de CI/CD — bnzbkp4/career (GitHub Actions)

Tradução do `.gitlab-ci.yml` original (GitLab CI + templates internos da Senior
Sistemas) para GitHub Actions, aplicada ao repositório
[bnzbkp4/career](https://github.com/bnzbkp4/career).

## Por que não dá para copiar o arquivo original direto

O `.gitlab-ci.yml` depende de:
- `include: project: $SCI_PROJECT_TEMPLATES` — templates hospedados num projeto
  GitLab **interno e privado** da Senior (`flow/validate/complete`,
  `flow/release/complete`, `flow/deploy/leaf`, `flow/deploy/homologx`,
  `flow/deploy/prod`).
- `bash senior-ci/java/sdl/ci.sh` — script proprietário do SDL (Secure
  Development Lifecycle) da Senior.
- Runners com a tag `openjdk17`, específicos da infraestrutura da Senior.

Nada disso existe fora do GitLab da Senior, então a tradução recria a
**intenção** de cada stage com ferramentas equivalentes de mercado, assumindo
projeto **Java/Maven** (inferido de `openjdk17`, `pit-reports`, `target/`).

## Mapeamento stage a stage

| Stage original | Job(s) original(is)                          | Arquivo GitHub Actions | Como foi traduzido |
|---|---|---|---|
| `validate`      | (do template)                                | `ci.yml` → `validate`  | `mvn validate` + `checkstyle:check` |
| `generate`      | (do template)                                | `ci.yml` → `generate`  | `mvn generate-sources` |
| `compile`       | (do template)                                | `ci.yml` → `compile`   | `mvn compile` + `package -DskipTests` |
| `report`        | (do template)                                | `ci.yml` → `report`    | `mvn test` + JaCoCo + `test-reporter` |
| `sast`          | (do template)                                | `ci.yml` → `sast`      | Semgrep (`p/java`) — trocável por CodeQL |
| `mutation`      | `mutation_test`                              | `ci.yml` → `mutation_test` | PIT (`pitest-maven`), só em `pull_request` (equivalente a `merge_request_event`) |
| `sca`           | (do template)                                | `ci.yml` → `sca`       | OWASP Dependency-Check |
| `pre-release`   | (do template, "complete" flow)               | `release.yml` → `pre_release` | `mvn verify` antes de liberar |
| `release`       | `release_major` / `release_minor` / `release_patch` (one-click) | `release.yml` → `release` | `workflow_dispatch` com input `bump` (major/minor/patch), versiona via `versions-maven-plugin`, cria tag + GitHub Release |
| `delivery`      | (do template)                                | `delivery.yml` → `delivery` | build final + anexa artefato à Release |
| `publish`       | (do template)                                | `delivery.yml` → `publish` | `mvn deploy` para o GitHub Packages |
| `deploy`        | `leaf` / `homologx` / `prod` (3 flows)       | `deploy.yml` → `deploy_leaf` / `deploy_homolog` / `deploy_prod` | 3 ambientes GitHub Environments encadeados |

## Como instalar no repositório

1. Copie a pasta `.github/workflows/` deste pacote para a raiz do repositório
   `bnzbkp4/career`.
2. Configure em **Settings → Environments** os 3 ambientes usados no deploy:
   - `leaf` — sem aprovação (deploy automático)
   - `homolog` — com "Required reviewers" (aprovação manual)
   - `prod` — com "Required reviewers" + "Deployment branches" restrito a tags
3. Configure os secrets necessários em **Settings → Secrets and variables → Actions**:
   - `SEMGREP_APP_TOKEN` (opcional, se usar Semgrep App; sem ele o job de SAST
     ainda roda em modo local/gratuito)
   - Credenciais reais de deploy para cada ambiente (hoje os jobs de deploy têm
     apenas um `echo` de placeholder — substitua pelo comando real: SSH,
     Kubernetes, Azure/AWS CLI, etc.)
4. Ajuste o caminho do artifact do PIT (`**/java/impl/target/pit-reports/`) se
   a estrutura de módulos do projeto real for diferente.

## Limitação importante

O repositório `bnzbkp4/career` está **vazio** no momento — não existe
`pom.xml`, código-fonte nem estrutura de módulos. Os workflows acima foram
escritos para uma estrutura Maven padrão (single ou multi-módulo) mas **não
puderam ser testados de fato** rodando o pipeline, porque não há projeto para
compilar. Assim que o código for adicionado ao repositório, valide os
workflows abrindo um PR de teste e observando a aba **Actions**.
