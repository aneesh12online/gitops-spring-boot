# GitOps for Spring Boot: the Parcel services

Companion code for the book *GitOps for Spring Boot*. The deployment
configuration lives in a second repository,
[gitops-spring-boot-config](https://github.com/aneesh12online/gitops-spring-boot-config).

## You need
Docker, kind, kubectl, git, Java 25, Maven 3.9+, and for later chapters
helm, kustomize, argocd, flux, kubeseal, sops and age.

## Start
```bash
git clone https://github.com/aneesh12online/gitops-spring-boot
git clone https://github.com/aneesh12online/gitops-spring-boot-config
cd gitops-spring-boot
mvn verify        # tests need Docker (Testcontainers)
lab/up.sh         # cluster, registry, Git server, Argo CD
lab/images.sh     # build and push version 1.0.0
```

| Folder | Used in |
|---|---|
| `services/` | Chapter 5 onwards |
| `lab/` | Chapters 4, 15 |
| `.github/workflows/` | Chapter 10 |
| `drills/` | Chapter 24 |

The book uses tags `1.1.0` (adds a column) and `1.2.0` (renames a column, to
show why that is dangerous). They are the git tag `v1.1.0` and the branch
`drill/breaking-rename`: check one out and run `lab/images.sh <version>`.
