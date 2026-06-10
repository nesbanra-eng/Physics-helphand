package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.PhysicsViewModel
import com.example.ui.viewmodel.UserAccount
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: PhysicsViewModel,
    modifier: Modifier = Modifier
) {
    val users = viewModel.registeredUsersList
    val sdf = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = Amber500
                        )
                        Text(
                            text = "Admin Panel",
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            fontSize = 20.sp
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = { viewModel.logout() },
                        colors = ButtonDefaults.textButtonColors(contentColor = Amber500)
                    ) {
                        Icon(Icons.Default.Logout, contentDescription = "Log Out")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Log Out", fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Slate950
                )
            )
        },
        containerColor = Slate950,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            
            // Stats card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Slate800, RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = Slate900),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "ACADEMY ANALYTICS OVERVIEW",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Amber500,
                        letterSpacing = 1.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Stat 1: Users
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(Slate950, RoundedCornerShape(16.dp))
                                .padding(12.dp)
                        ) {
                            Text("Students", fontSize = 11.sp, color = Slate400)
                            Text(
                                text = "${users.size}",
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }

                        // Stat 2: System Status
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(Slate950, RoundedCornerShape(16.dp))
                                .padding(12.dp)
                        ) {
                            Text("Lab Status", fontSize = 11.sp, color = Slate400)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(Color(0xFF10B981), CircleShape)
                                )
                                Text(
                                    text = "ACTIVE",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF10B981)
                                )
                            }
                        }
                    }

                    // Simulated Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = {
                                val demoUsers = listOf(
                                    UserAccount("Rahul Sharma", "rahul.sharma@gmail.com", "9876543210", System.currentTimeMillis() - 1200000),
                                    UserAccount("Priya Patel", "priya.p@academia.edu", "8765432109", System.currentTimeMillis() - 600000),
                                    UserAccount("Prof. Arnab", "arnabsi2@gmail.com", "9999999999", System.currentTimeMillis())
                                )
                                // Overwrite or add
                                val combined = (viewModel.registeredUsersList + demoUsers).distinctBy { it.email }
                                viewModel.initiateRegistration(combined[0].name, combined[0].email, combined[0].phone)
                                viewModel.verifyOtpAndLogin(viewModel.currentOtp) // fully registers and clears
                                
                                // Save all to guarantee they are inside
                                val field = viewModel.javaClass.getDeclaredMethod("saveRegisteredUsers", List::class.java)
                                field.isAccessible = true
                                field.invoke(viewModel, combined)
                                viewModel.speak("Simulated typical academic student profiles successfully dispatched.")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1.3f),
                            contentPadding = PaddingValues(vertical = 10.dp)
                        ) {
                            Icon(Icons.Default.GroupAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Inject Demo Users", fontSize = 12.sp, color = Color.White)
                        }

                        Button(
                            onClick = {
                                viewModel.clearAllUsers()
                                viewModel.speak("Student records table fully cleared.")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7F1D1D)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 10.dp)
                        ) {
                            Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Clear All", fontSize = 12.sp, color = Color.White)
                        }
                    }
                }
            }

            // Student Accounts List
            Text(
                text = "REGISTERED STUDENT CREDENTIALS (${users.size})",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Slate400,
                letterSpacing = 1.5.sp
            )

            if (users.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(Slate900.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                        .border(1.dp, Slate800, RoundedCornerShape(24.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Group,
                            contentDescription = null,
                            tint = Slate500,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "No Students Registered Yet",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Slate400
                        )
                        Text(
                            text = "Students registering from the welcome screen will occupy entries here.",
                            fontSize = 12.sp,
                            color = Slate500,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(users) { user ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Slate900),
                            border = BorderStroke(1.dp, Slate800)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = user.name,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Email,
                                            contentDescription = null,
                                            tint = Indigo400,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = user.email,
                                            fontSize = 12.sp,
                                            color = Slate200
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Phone,
                                            contentDescription = null,
                                            tint = Sky400,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = user.phone,
                                            fontSize = 12.sp,
                                            color = Slate200
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Registered: ${sdf.format(Date(user.registeredAt))}",
                                        fontSize = 10.sp,
                                        color = Slate500
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        viewModel.deleteUser(user.email)
                                        viewModel.speak("Account of ${user.name} removed successfully.")
                                    },
                                    colors = IconButtonDefaults.iconButtonColors(
                                        contentColor = Color(0xFFEF4444)
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Delete User account"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
