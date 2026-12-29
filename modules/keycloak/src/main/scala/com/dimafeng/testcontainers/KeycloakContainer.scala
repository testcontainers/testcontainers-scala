package com.dimafeng.testcontainers

import dasniko.testcontainers.keycloak.{KeycloakContainer => JavaKeycloakContainer}
import org.keycloak.admin.client.Keycloak
import org.testcontainers.utility.DockerImageName

class KeycloakContainer(
    dockerImageName: DockerImageName,
    realmImportFiles: Seq[String]
) extends SingleContainer[JavaKeycloakContainer] {
  override val container: JavaKeycloakContainer =
    new JavaKeycloakContainer(dockerImageName)
      .withRealmImportFiles(realmImportFiles: _*)

  def authServerUrl: String = container.getAuthServerUrl

  def adminUsername: String = container.getAdminUsername

  def adminPassword: String = container.getAdminPassword

  def adminClient: Keycloak = container.getKeycloakAdminClient
}

object KeycloakContainer {
  val defaultImage: String = "quay.io/keycloak/keycloak"
  val defaultTag: String = "26.8.2"
  val defaultDockerImageName: String = s"$defaultImage:$defaultTag"

  case class Def(
      dockerImageName: DockerImageName =
        DockerImageName.parse(defaultDockerImageName),
      realmImportFiles: Seq[String] = Seq.empty
  ) extends ContainerDef {
    override type Container = KeycloakContainer

    override protected def createContainer(): KeycloakContainer =
      new KeycloakContainer(dockerImageName, realmImportFiles)
  }

  def apply(
      dockerImageName: DockerImageName =
        DockerImageName.parse(defaultDockerImageName),
      realmImportFiles: Seq[String] = Seq.empty
  ): KeycloakContainer =
    new KeycloakContainer(dockerImageName, realmImportFiles)
}
