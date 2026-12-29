package com.dimafeng.testcontainers

import com.dimafeng.testcontainers.scalatest.TestContainersForAll
import org.scalatest.flatspec.AnyFlatSpec

import scala.io.Source

class KeycloakSpec extends AnyFlatSpec with TestContainersForAll {
  override type Containers = KeycloakContainer

  override def startContainers(): KeycloakContainer =
    KeycloakContainer.Def(realmImportFiles = Seq("test-realm.json")).start()

  "Keycloak container" should "import the realm" in withContainers { keycloak =>
    val adminClient = keycloak.adminClient
    try assert(adminClient.realm("test").toRepresentation.isEnabled)
    finally adminClient.close()
  }

  it should "serve the realm's OpenID configuration" in withContainers { keycloak =>
    val source = Source.fromURL(
      s"${keycloak.authServerUrl}/realms/test/.well-known/openid-configuration"
    )
    try assert(source.mkString.contains(s""""issuer":"${keycloak.authServerUrl}/realms/test""""))
    finally source.close()
  }
}
