package com.example.price_plot

import com.example.price_plot.ui.theme.CardBg
import com.example.price_plot.ui.theme.SunshineGradient
import com.example.price_plot.ui.theme.DeepBlue
import com.example.price_plot.ui.theme.OrangeAccent
import com.example.price_plot.ui.theme.TextDark
import com.example.price_plot.ui.theme.TextMedium
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.price_plot.viewmodel.FetchState
import com.example.price_plot.viewmodel.PriceViewModel

@Composable
fun AddProductDialog(
    onDismiss: () -> Unit,
    onProductFetched: (Int) -> Unit,
    priceViewModel: PriceViewModel = viewModel(LocalContext.current as ComponentActivity)
) {
    val fetchState by priceViewModel.fetchState.collectAsState()
    var url by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val clipboardManager = LocalClipboardManager.current

    LaunchedEffect(fetchState) {
        when (val state = fetchState) {
            is FetchState.Success -> onProductFetched(state.product.productId)
            is FetchState.Error   -> errorMsg = state.message
            else                  -> Unit
        }
    }

    val isLoading = fetchState is FetchState.Loading

    Dialog(onDismissRequest = { if (!isLoading) onDismiss() }) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardBg, RoundedCornerShape(16.dp))
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .background(SunshineGradient, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                Text(
                    text       = "Add Product",
                    fontSize   = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color      = TextDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text      = "Paste a product URL to compare prices",
                    fontSize  = 13.sp,
                    color     = TextMedium,
                    textAlign = TextAlign.Center
                )
                }
                Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value         = url,
                    onValueChange = { url = it; errorMsg = null },
                    label         = { Text("Product URL", color = TextMedium) },
                    leadingIcon   = {
                        Icon(Icons.Filled.Link, contentDescription = null, tint = OrangeAccent)
                    },
                    trailingIcon  = {
                        IconButton(onClick = {
                            val text = clipboardManager.getText()?.text
                            if (!text.isNullOrBlank()) { url = text; errorMsg = null }
                        }) {
                            Icon(Icons.Filled.ContentPaste, contentDescription = "Paste", tint = OrangeAccent)
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    singleLine    = true,
                    enabled       = !isLoading,
                    modifier      = Modifier.fillMaxWidth(),
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = OrangeAccent,
                        unfocusedBorderColor = Color.Gray,
                        focusedTextColor     = TextDark,
                        unfocusedTextColor   = TextDark
                    )
                )

                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = errorMsg!!, color = Color(0xFFDC2626), fontSize = 13.sp)
                }

                if (isLoading) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = OrangeAccent, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("PriceLens is comparing prices...", color = TextMedium, fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick  = onDismiss,
                        enabled  = !isLoading,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel", color = TextMedium)
                    }

                    Button(
                        onClick  = {
                            val trimmed = url.trim()
                            when {
                                trimmed.isBlank()            -> errorMsg = "Please enter a product URL"
                                !trimmed.startsWith("http")  -> errorMsg = "URL must start with http:// or https://"
                                else -> { errorMsg = null; priceViewModel.fetchProduct(trimmed) }
                            }
                        },
                        enabled  = !isLoading,
                        modifier = Modifier.weight(1f),
                        colors   = ButtonDefaults.buttonColors(
                            containerColor         = DeepBlue,
                            disabledContainerColor = Color.Gray
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text       = if (isLoading) "Fetching..." else "Fetch Prices",
                            fontWeight = FontWeight.SemiBold,
                            color      = Color.White
                        )
                    }
                }
                }
            }
        }
    }
}
