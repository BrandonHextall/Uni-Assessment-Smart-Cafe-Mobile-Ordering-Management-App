package com.example.scoa.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun PrivacyPolicyScreen(navController: NavController) {
    AppScaffold(navController) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Privacy Policy",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = "Last updated: 27 November 2026",
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = "1. Introduction",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = """
                    This Privacy Policy explains how [App/Business Name]
                    collects, uses and protects personal information when
                    you use the café ordering application.

                    We are responsible for handling your personal information
                    in accordance with applicable data protection legislation.
                """.trimIndent()
            )

            Text(
                text = "2. Information We Collect",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = """
                    The application may collect the following information:

                    • Full name
                    • Email address
                    • Delivery address
                    • Account authentication information
                    • Order history
                    • Shopping cart information
                """.trimIndent()
            )

            Text(
                text = "3. How We Use Your Information",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = """
                    We use this information to:

                    • Create and manage customer accounts.
                    • Authenticate users.
                    • Process and manage café orders.
                    • Provide delivery information.
                    • Display previous orders.
                    • Provide customer support.
                    • Maintain the security and operation of the application.
                """.trimIndent()
            )

            Text(
                text = "4. Storage and Security",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = """
                    Account authentication is handled using Firebase
                    Authentication. Application data is stored using the
                    application's Room database.

                    Appropriate measures should be taken to protect
                    information against unauthorised access, alteration
                    or disclosure.
                """.trimIndent()
            )

            Text(
                text = "5. Sharing Information",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = """
                    We do not sell customers' personal information.

                    Information may be processed by service providers
                    necessary to operate the application. The providers
                    and purposes of any such processing should be
                    identified in this policy.

                    If you use address search, the app sends the
                    search text you enter to Geoapify to find
                    matching addresses.
                    As you type in the delivery address, the app sends the address text
                    to Geoapify to find matching addresses.
                """.trimIndent()
            )

            Text(
                text = "6. Data Retention",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = """
                    Personal information should only be retained for as
                    long as necessary for the purposes explained in this
                    policy, subject to applicable legal requirements.
                """.trimIndent()
            )

            Text(
                text = "7. Your Rights",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = """
                    Depending on the circumstances, you may have rights
                    to request access to, correction or deletion of your
                    personal information, and to exercise other rights
                    under applicable data protection law.
                """.trimIndent()
            )

            Text(
                text = "8. Contact Information",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = """
                    For questions about this Privacy Policy or how
                    personal information is handled, contact:

                    [Business/Organisation Name]
                    [Contact Email Address]
                """.trimIndent()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Back")
            }
        }
    }
}