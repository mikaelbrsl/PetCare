package br.edu.ifpb.petcare.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCartCheckout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.edu.ifpb.petcare.data.model.Pet
import br.edu.ifpb.petcare.data.model.PetProduct
import br.edu.ifpb.petcare.ui.components.EmptyStateView
import br.edu.ifpb.petcare.ui.components.PetSelectorDropdown
import br.edu.ifpb.petcare.ui.components.StatusBadge
import java.util.Locale

private val ptBrLocale = Locale.forLanguageTag("pt-BR")

@Composable
fun ProductsScreen(
    pets: List<Pet>,
    products: List<PetProduct>,
    pendingRestockTotal: Double = 0.0,
    inStockTotal: Double = 0.0,
    onAddProduct: (Int?, String, String, Double, String, Boolean) -> Unit,
    onToggleRestock: (PetProduct) -> Unit,
    onDeleteProduct: (PetProduct) -> Unit
) {
    var selectedPetId by remember { mutableStateOf<Int?>(null) }
    var stockFilter by remember { mutableStateOf("Todos") }
    var showAddDialog by remember { mutableStateOf(false) }

    val filteredProducts = remember(products, selectedPetId, stockFilter) {
        products.filter { prod ->
            val matchesPet = selectedPetId == null || prod.petId == selectedPetId
            val matchesStock = when (stockFilter) {
                "Precisa repor" -> prod.needsRestock
                "Em estoque" -> !prod.needsRestock
                else -> true
            }
            matchesPet && matchesStock
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = {
                    Text(
                        "Novo Produto",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Produtos & Suprimentos",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Gerencie rações, areia higiênica, brinquedos e controle o que precisa comprar.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (products.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Lista de Compras",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "R$ ${String.format(ptBrLocale, "%.2f", pendingRestockTotal)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Em Estoque",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "R$ ${String.format(ptBrLocale, "%.2f", inStockTotal)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (pets.isNotEmpty()) {
                PetSelectorDropdown(
                    pets = pets,
                    selectedPetId = selectedPetId,
                    onPetSelected = { selectedPetId = it }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Todos", "Precisa repor", "Em estoque").forEach { filter ->
                    FilterChip(
                        selected = stockFilter == filter,
                        onClick = { stockFilter = filter },
                        shape = MaterialTheme.shapes.small,
                        label = { Text(filter, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredProducts.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Rounded.ShoppingBag,
                    title = "Nenhum produto encontrado",
                    subtitle = "Toque em 'Novo Produto' para adicionar suprimentos ou ajuste os filtros."
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(filteredProducts, key = { it.id }) { prod ->
                        val petName = pets.find { it.id == prod.petId }?.name ?: "Todos os Pets"
                        val formattedPrice = String.format(ptBrLocale, "%.2f", prod.price)
                        ElevatedCard(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ShoppingBag,
                                    contentDescription = null,
                                    tint = if (prod.needsRestock) {
                                        MaterialTheme.colorScheme.tertiary
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${prod.category.uppercase()} • $petName",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (prod.needsRestock) {
                                            MaterialTheme.colorScheme.tertiary
                                        } else {
                                            MaterialTheme.colorScheme.primary
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = prod.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Qtd: ${prod.quantity} • R$ $formattedPrice",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    StatusBadge(
                                        text = if (prod.needsRestock) "Precisa repor" else "Em estoque",
                                        containerColor = if (prod.needsRestock) {
                                            MaterialTheme.colorScheme.tertiaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.primaryContainer
                                        },
                                        contentColor = if (prod.needsRestock) {
                                            MaterialTheme.colorScheme.onTertiaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        }
                                    )
                                }
                                IconButton(
                                    onClick = { onToggleRestock(prod) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.ShoppingCartCheckout,
                                        contentDescription = "Alternar estoque",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteProduct(prod) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.Delete,
                                        contentDescription = "Excluir",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddProductDialog(
            pets = pets,
            preselectedPetId = selectedPetId,
            onDismiss = { showAddDialog = false },
            onConfirm = { petId, name, category, price, qty, restock ->
                onAddProduct(petId, name, category, price, qty, restock)
                showAddDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddProductDialog(
    pets: List<Pet>,
    preselectedPetId: Int?,
    onDismiss: () -> Unit,
    onConfirm: (Int?, String, String, Double, String, Boolean) -> Unit
) {
    var selectedPetId by remember { mutableStateOf(preselectedPetId) }
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Alimentação") }
    var priceText by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var needsRestock by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Cadastrar Produto",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (pets.isNotEmpty()) {
                    PetSelectorDropdown(
                        pets = pets,
                        selectedPetId = selectedPetId,
                        onPetSelected = { selectedPetId = it },
                        allowAllOption = true,
                        label = "Associar ao Pet"
                    )
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Alimentação", "Higiene", "Acessório", "Brinquedo").forEach { c ->
                        FilterChip(
                            selected = category == c,
                            onClick = { category = c },
                            shape = MaterialTheme.shapes.small,
                            label = { Text(c, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        showError = false
                    },
                    label = { Text("Nome do Produto *") },
                    placeholder = { Text("Ex: Ração Golden 10kg") },
                    isError = showError && name.isBlank(),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = { Text("Quantidade/Peso") },
                        placeholder = { Text("Ex: 1 saco 10kg") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text("Preço (R$)") },
                        placeholder = { Text("150,00") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = needsRestock, onCheckedChange = { needsRestock = it })
                    Text(
                        "Marcar para comprar / repor estoque",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (showError) {
                    Text(
                        text = "Informe o nome do produto.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) {
                        showError = true
                    } else {
                        val price = priceText.replace(",", ".").toDoubleOrNull() ?: 0.0
                        onConfirm(
                            selectedPetId,
                            name,
                            category,
                            price,
                            quantity.ifBlank { "1 un" },
                            needsRestock
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
