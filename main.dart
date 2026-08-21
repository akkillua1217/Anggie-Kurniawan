// ============================================================================
// APLIKASI CATATAN KEUANGAN LENGKAP (CASH / CASHLESS)
// Single-File Flutter (main.dart)
// ============================================================================

import 'package:flutter/material.dart';
import 'package:intl/intl.dart';

void main() {
  runApp(const CatatanKeuanganApp());
}

// ----------------------------------------------------------------------------
// ENUMS & MODELS
// ----------------------------------------------------------------------------

enum TransactionType { expense, income, transfer }
enum AccountType { cash, cashless }

class TransactionModel {
  final String id;
  final String title;
  final double amount;
  final TransactionType type;
  final AccountType accountType;
  final String subAccount;
  final AccountType? transferToAccountType;
  final String? transferToSubAccount;
  final String category;
  final DateTime date;
  final String note;

  TransactionModel({
    required this.id,
    required this.title,
    required this.amount,
    required this.type,
    required this.accountType,
    required this.subAccount,
    this.transferToAccountType,
    this.transferToSubAccount,
    required this.category,
    required this.date,
    this.note = '',
  });

  TransactionModel copyWith({
    String? id,
    String? title,
    double? amount,
    TransactionType? type,
    AccountType? accountType,
    String? subAccount,
    AccountType? transferToAccountType,
    String? transferToSubAccount,
    String? category,
    DateTime? date,
    String? note,
  }) {
    return TransactionModel(
      id: id ?? this.id,
      title: title ?? this.title,
      amount: amount ?? this.amount,
      type: type ?? this.type,
      accountType: accountType ?? this.accountType,
      subAccount: subAccount ?? this.subAccount,
      transferToAccountType: transferToAccountType ?? this.transferToAccountType,
      transferToSubAccount: transferToSubAccount ?? this.transferToSubAccount,
      category: category ?? this.category,
      date: date ?? this.date,
      note: note ?? this.note,
    );
  }
}

// ----------------------------------------------------------------------------
// MAIN APPLICATION ROOT
// ----------------------------------------------------------------------------

class CatatanKeuanganApp extends StatelessWidget {
  const CatatanKeuanganApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Catatan Keuangan',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        useMaterial3: true,
        colorSchemeSeed: const Color(0xFF6750A4),
        scaffoldBackgroundColor: const Color(0xFFF7F2FA),
        cardTheme: const CardTheme(
          color: Colors.white,
          elevation: 0,
          margin: EdgeInsets.zero,
        ),
      ),
      home: const MainNavigationScreen(),
    );
  }
}

// ----------------------------------------------------------------------------
// MAIN NAVIGATION SCREEN
// ----------------------------------------------------------------------------

class MainNavigationScreen extends StatefulWidget {
  const MainNavigationScreen({super.key});

  @override
  State<MainNavigationScreen> createState() => _MainNavigationScreenState();
}

class _MainNavigationScreenState extends State<MainNavigationScreen> {
  int _currentIndex = 0;

  // List of initial sample transactions
  final List<TransactionModel> _transactions = [
    TransactionModel(
      id: '1',
      title: 'Gaji Bulanan',
      amount: 8500000,
      type: TransactionType.income,
      accountType: AccountType.cashless,
      subAccount: 'BCA',
      category: 'Gaji',
      date: DateTime.now().subtract(const Duration(days: 3)),
      note: 'Transfer gaji kantor',
    ),
    TransactionModel(
      id: '2',
      title: 'Tarik Tunai ATM',
      amount: 1000000,
      type: TransactionType.transfer,
      accountType: AccountType.cashless,
      subAccount: 'BCA',
      transferToAccountType: AccountType.cash,
      transferToSubAccount: 'Dompet Tunai',
      category: 'Transfer',
      date: DateTime.now().subtract(const Duration(days: 2)),
      note: 'Tarik tunai untuk pegangan',
    ),
    TransactionModel(
      id: '3',
      title: 'Makan Siang Warteg',
      amount: 28000,
      type: TransactionType.expense,
      accountType: AccountType.cash,
      subAccount: 'Dompet Tunai',
      category: 'Makanan & Minuman',
      date: DateTime.now().subtract(const Duration(days: 1)),
      note: 'Nasi rames + teh manis',
    ),
    TransactionModel(
      id: '4',
      title: 'Kopi Cafe (QRIS)',
      amount: 45000,
      type: TransactionType.expense,
      accountType: AccountType.cashless,
      subAccount: 'GoPay QRIS',
      category: 'Makanan & Minuman',
      date: DateTime.now().subtract(const Duration(hours: 5)),
      note: 'Scan QRIS di kasir cafe',
    ),
    TransactionModel(
      id: '5',
      title: 'Belanja Supermarket',
      amount: 620000,
      type: TransactionType.expense,
      accountType: AccountType.cashless,
      subAccount: 'Mandiri',
      category: 'Belanja',
      date: DateTime.now().subtract(const Duration(hours: 2)),
      note: 'Kebutuhan bulanan',
    ),
  ];

  // Helper formatting currency
  static String formatRupiah(double amount) {
    final formatter = NumberFormat.currency(
      locale: 'id_ID',
      symbol: 'Rp ',
      decimalDigits: 0,
    );
    return formatter.format(amount);
  }

  // Calculate balances
  double get totalCashBalance {
    double total = 0;
    for (var tx in _transactions) {
      if (tx.type == TransactionType.income && tx.accountType == AccountType.cash) {
        total += tx.amount;
      } else if (tx.type == TransactionType.expense && tx.accountType == AccountType.cash) {
        total -= tx.amount;
      } else if (tx.type == TransactionType.transfer) {
        if (tx.accountType == AccountType.cashless && tx.transferToAccountType == AccountType.cash) {
          total += tx.amount;
        } else if (tx.accountType == AccountType.cash && tx.transferToAccountType == AccountType.cashless) {
          total -= tx.amount;
        }
      }
    }
    return total;
  }

  double get totalCashlessBalance {
    double total = 0;
    for (var tx in _transactions) {
      if (tx.type == TransactionType.income && tx.accountType == AccountType.cashless) {
        total += tx.amount;
      } else if (tx.type == TransactionType.expense && tx.accountType == AccountType.cashless) {
        total -= tx.amount;
      } else if (tx.type == TransactionType.transfer) {
        if (tx.accountType == AccountType.cash && tx.transferToAccountType == AccountType.cashless) {
          total += tx.amount;
        } else if (tx.accountType == AccountType.cashless && tx.transferToAccountType == AccountType.cash) {
          total -= tx.amount;
        }
      }
    }
    return total;
  }

  double get netBalance => totalCashBalance + totalCashlessBalance;

  double get totalIncome => _transactions
      .where((tx) => tx.type == TransactionType.income)
      .fold(0.0, (sum, item) => sum + item.amount);

  double get totalExpense => _transactions
      .where((tx) => tx.type == TransactionType.expense)
      .fold(0.0, (sum, item) => sum + item.amount);

  double get totalCashExpense => _transactions
      .where((tx) => tx.type == TransactionType.expense && tx.accountType == AccountType.cash)
      .fold(0.0, (sum, item) => sum + item.amount);

  double get totalCashlessExpense => _transactions
      .where((tx) => tx.type == TransactionType.expense && tx.accountType == AccountType.cashless)
      .fold(0.0, (sum, item) => sum + item.amount);

  void _addOrEditTransaction([TransactionModel? existingTx]) {
    showModalBottomSheet(
      context: context,
      isScrollControlled: true,
      backgroundColor: Colors.white,
      shape: const RoundedRectangleKey(
        borderRadius: BorderRadius.vertical(top: Radius.circular(24)),
      ),
      builder: (ctx) => AddEditTransactionModal(
        existingTx: existingTx,
        onSave: (tx) {
          setState(() {
            if (existingTx != null) {
              final idx = _transactions.indexWhere((item) => item.id == tx.id);
              if (idx != -1) _transactions[idx] = tx;
            } else {
              _transactions.insert(0, tx);
            }
          });
        },
        onDelete: (id) {
          setState(() {
            _transactions.removeWhere((item) => item.id == id);
          });
        },
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: SafeArea(
        child: IndexedStack(
          index: _currentIndex,
          children: [
            // Tab 0: Dashboard
            _buildDashboardTab(),
            // Tab 1: Transaksi
            _buildTransactionsTab(),
            // Tab 2: Statistik
            _buildAnalyticsTab(),
            // Tab 3: Dompet
            _buildWalletsTab(),
          ],
        ),
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: () => _addOrEditTransaction(),
        backgroundColor: const Color(0xFF00875A),
        foregroundColor: Colors.white,
        child: const Icon(Icons.add),
      ),
      bottomNavigationBar: NavigationBar(
        selectedIndex: _currentIndex,
        onDestinationSelected: (index) {
          setState(() => _currentIndex = index);
        },
        destinations: const [
          NavigationDestination(
            icon: Icon(Icons.home_outlined),
            selectedIcon: Icon(Icons.home),
            label: 'Beranda',
          ),
          NavigationDestination(
            icon: Icon(Icons.receipt_long_outlined),
            selectedIcon: Icon(Icons.receipt_long),
            label: 'Transaksi',
          ),
          NavigationDestination(
            icon: Icon(Icons.bar_chart_outlined),
            selectedIcon: Icon(Icons.bar_chart),
            label: 'Statistik',
          ),
          NavigationDestination(
            icon: Icon(Icons.account_balance_wallet_outlined),
            selectedIcon: Icon(Icons.account_balance_wallet),
            label: 'Dompet',
          ),
        ],
      ),
    );
  }

  // --------------------------------------------------------------------------
  // TAB 1: DASHBOARD
  // --------------------------------------------------------------------------
  Widget _buildDashboardTab() {
    return ListView(
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
      children: [
        // Header
        Row(
          mainAxisAlignment: MainAxisAlignment.spaceBetween,
          children: [
            const Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  'Catatan Keuangan',
                  style: TextStyle(
                    fontSize: 20,
                    fontWeight: FontWeight.bold,
                    color: Color(0xFF00875A),
                  ),
                ),
                Text(
                  'Kelola Cash & Cashless',
                  style: TextStyle(fontSize: 12, color: Colors.grey),
                ),
              ],
            ),
            IconButton(
              icon: const Icon(Icons.refresh, color: Colors.grey),
              onPressed: () {
                ScaffoldMessenger.of(context).showSnackBar(
                  const SnackBar(content: Text('Data disegarkan')),
                );
              },
            ),
          ],
        ),
        const SizedBox(height: 16),

        // Hero Gradient Balance Card
        Container(
          padding: const EdgeInsets.all(20),
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(24),
            gradient: const LinearGradient(
              colors: [Color(0xFF0F2B48), Color(0xFF005B3C), Color(0xFF064E3B)],
              begin: Alignment.topLeft,
              end: Alignment.bottomRight,
            ),
            boxShadow: [
              BoxShadow(
                color: Colors.black.withOpacity(0.15),
                blurRadius: 10,
                offset: const Offset(0, 4),
              ),
            ],
          ),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              const Text(
                'Total Saldo Keseluruhan',
                style: TextStyle(color: Colors.white70, fontSize: 13),
              ),
              const SizedBox(height: 6),
              Text(
                formatRupiah(netBalance),
                style: const TextStyle(
                  color: Colors.white,
                  fontSize: 26,
                  fontWeight: FontWeight.bold,
                ),
              ),
              const SizedBox(height: 16),

              // Split Cash & Cashless
              Row(
                children: [
                  Expanded(
                    child: Container(
                      padding: const EdgeInsets.all(12),
                      decoration: BoxDecoration(
                        color: Colors.white.withOpacity(0.12),
                        borderRadius: BorderRadius.circular(14),
                      ),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          const Row(
                            children: [
                              Icon(Icons.payments, size: 14, color: Color(0xFF67E8F9)),
                              SizedBox(width: 4),
                              Text(
                                '💵 Saldo Cash',
                                style: TextStyle(color: Colors.white, fontSize: 11, fontWeight: FontWeight.bold),
                              ),
                            ],
                          ),
                          const SizedBox(height: 4),
                          Text(
                            formatRupiah(totalCashBalance),
                            style: const TextStyle(color: Colors.white, fontSize: 14, fontWeight: FontWeight.bold),
                          ),
                        ],
                      ),
                    ),
                  ),
                  const SizedBox(width: 10),
                  Expanded(
                    child: Container(
                      padding: const EdgeInsets.all(12),
                      decoration: BoxDecoration(
                        color: Colors.white.withOpacity(0.12),
                        borderRadius: BorderRadius.circular(14),
                      ),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          const Row(
                            children: [
                              Icon(Icons.account_balance, size: 14, color: Color(0xFFC084FC)),
                              SizedBox(width: 4),
                              Text(
                                '💳 Cashless',
                                style: TextStyle(color: Colors.white, fontSize: 11, fontWeight: FontWeight.bold),
                              ),
                            ],
                          ),
                          const SizedBox(height: 4),
                          Text(
                            formatRupiah(totalCashlessBalance),
                            style: const TextStyle(color: Colors.white, fontSize: 14, fontWeight: FontWeight.bold),
                          ),
                        ],
                      ),
                    ),
                  ),
                ],
              ),
            ],
          ),
        ),
        const SizedBox(height: 16),

        // Quick Actions
        Row(
          children: [
            _quickActionButton(
              icon: Icons.remove,
              label: 'Pengeluaran',
              color: const Color(0xFFE53935),
              onTap: () => _addOrEditTransaction(),
            ),
            const SizedBox(width: 8),
            _quickActionButton(
              icon: Icons.add,
              label: 'Pemasukan',
              color: const Color(0xFF10B981),
              onTap: () => _addOrEditTransaction(),
            ),
            const SizedBox(width: 8),
            _quickActionButton(
              icon: Icons.sync_alt,
              label: 'Transfer Kas',
              color: const Color(0xFF2563EB),
              onTap: () => _addOrEditTransaction(),
            ),
          ],
        ),
        const SizedBox(height: 16),

        // Recent Transactions Section
        Row(
          mainAxisAlignment: MainAxisAlignment.spaceBetween,
          children: [
            const Text(
              'Transaksi Terbaru',
              style: TextStyle(fontSize: 16, fontWeight: FontWeight.bold),
            ),
            TextButton(
              onPressed: () => setState(() => _currentIndex = 1),
              child: const Text('Lihat Semua'),
            ),
          ],
        ),
        ..._transactions.take(4).map((tx) => _buildTransactionCard(tx)),
      ],
    );
  }

  Widget _quickActionButton({
    required IconData icon,
    required String label,
    required Color color,
    required VoidCallback onTap,
  }) {
    return Expanded(
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(16),
        child: Container(
          padding: const EdgeInsets.symmetric(vertical: 12),
          decoration: BoxDecoration(
            color: Colors.white,
            borderRadius: BorderRadius.circular(16),
            border: Border.all(color: Colors.grey.shade200),
          ),
          child: Column(
            children: [
              CircleAvatar(
                radius: 18,
                backgroundColor: color.withOpacity(0.15),
                child: Icon(icon, size: 18, color: color),
              ),
              const SizedBox(height: 6),
              Text(
                label,
                style: const TextStyle(fontSize: 11, fontWeight: FontWeight.w600),
              ),
            ],
          ),
        ),
      ),
    );
  }

  // --------------------------------------------------------------------------
  // TAB 2: TRANSACTIONS LIST
  // --------------------------------------------------------------------------
  Widget _buildTransactionsTab() {
    return ListView(
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
      children: [
        const Text(
          'Semua Transaksi',
          style: TextStyle(fontSize: 20, fontWeight: FontWeight.bold),
        ),
        const SizedBox(height: 12),
        ..._transactions.map((tx) => _buildTransactionCard(tx)),
      ],
    );
  }

  // --------------------------------------------------------------------------
  // TAB 3: ANALYTICS
  // --------------------------------------------------------------------------
  Widget _buildAnalyticsTab() {
    final totalExp = totalExpense;
    final cashPct = totalExp > 0 ? ((totalCashExpense / totalExp) * 100).toInt() : 0;
    final cashlessPct = totalExp > 0 ? 100 - cashPct : 0;

    return ListView(
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
      children: [
        const Text(
          'Statistik Keuangan',
          style: TextStyle(fontSize: 20, fontWeight: FontWeight.bold),
        ),
        const SizedBox(height: 16),

        // Cash vs Cashless Comparison Card
        Card(
          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(18)),
          child: Padding(
            padding: const EdgeInsets.all(16),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                const Text(
                  'Perbandingan Pengeluaran: Cash vs Cashless',
                  style: TextStyle(fontWeight: FontWeight.bold, fontSize: 14),
                ),
                const SizedBox(height: 12),
                Row(
                  children: [
                    Expanded(
                      child: Container(
                        padding: const EdgeInsets.all(12),
                        decoration: BoxDecoration(
                          color: const Color(0xFF0288D1).withOpacity(0.1),
                          borderRadius: BorderRadius.circular(12),
                        ),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text('💵 Cash ($cashPct%)', style: const TextStyle(fontWeight: FontWeight.bold, color: Color(0xFF0288D1))),
                            const SizedBox(height: 4),
                            Text(formatRupiah(totalCashExpense), style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 13)),
                          ],
                        ),
                      ),
                    ),
                    const SizedBox(width: 8),
                    Expanded(
                      child: Container(
                        padding: const EdgeInsets.all(12),
                        decoration: BoxDecoration(
                          color: const Color(0xFF7C3AED).withOpacity(0.1),
                          borderRadius: BorderRadius.circular(12),
                        ),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text('💳 Cashless ($cashlessPct%)', style: const TextStyle(fontWeight: FontWeight.bold, color: Color(0xFF7C3AED))),
                            const SizedBox(height: 4),
                            Text(formatRupiah(totalCashlessExpense), style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 13)),
                          ],
                        ),
                      ),
                    ),
                  ],
                ),
              ],
            ),
          ),
        ),
      ],
    );
  }

  // --------------------------------------------------------------------------
  // TAB 4: WALLETS
  // --------------------------------------------------------------------------
  Widget _buildWalletsTab() {
    return ListView(
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
      children: [
        const Text(
          'Dompet & Rekening',
          style: TextStyle(fontSize: 20, fontWeight: FontWeight.bold),
        ),
        const SizedBox(height: 16),
        _walletCard(
          title: 'Dompet Tunai Fisik',
          subtitle: 'Uang lembaran & koin',
          amount: totalCashBalance,
          color: const Color(0xFF0288D1),
          badge: 'CASH',
        ),
        const SizedBox(height: 10),
        _walletCard(
          title: 'Rekening Bank & E-Wallet',
          subtitle: 'BCA, Mandiri, GoPay, QRIS',
          amount: totalCashlessBalance,
          color: const Color(0xFF7C3AED),
          badge: 'CASHLESS',
        ),
      ],
    );
  }

  Widget _walletCard({
    required String title,
    required String subtitle,
    required double amount,
    required Color color,
    required String badge,
  }) {
    return Card(
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16)),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Row(
          children: [
            CircleAvatar(
              backgroundColor: color.withOpacity(0.15),
              child: Icon(Icons.account_balance_wallet, color: color),
            ),
            const SizedBox(width: 12),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(title, style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 14)),
                  Text(subtitle, style: TextStyle(color: Colors.grey.shade600, fontSize: 11)),
                  const SizedBox(height: 4),
                  Text(formatRupiah(amount), style: TextStyle(fontWeight: FontWeight.bold, color: color, fontSize: 14)),
                ],
              ),
            ),
            Container(
              padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 4),
              decoration: BoxDecoration(
                color: color.withOpacity(0.12),
                borderRadius: BorderRadius.circular(8),
              ),
              child: Text(badge, style: TextStyle(color: color, fontSize: 10, fontWeight: FontWeight.bold)),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildTransactionCard(TransactionModel tx) {
    final isIncome = tx.type == TransactionType.income;
    final isTransfer = tx.type == TransactionType.transfer;
    final isCash = tx.accountType == AccountType.cash;

    final color = isTransfer
        ? const Color(0xFF2563EB)
        : isIncome
            ? const Color(0xFF10B981)
            : const Color(0xFFE53935);

    final sign = isTransfer ? '⇄ ' : isIncome ? '+ ' : '- ';

    return Card(
      margin: const EdgeInsets.only(bottom: 10),
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16)),
      child: ListTile(
        onTap: () => _addOrEditTransaction(tx),
        leading: CircleAvatar(
          backgroundColor: color.withOpacity(0.15),
          child: Icon(
            isTransfer ? Icons.sync_alt : isIncome ? Icons.arrow_downward : Icons.arrow_upward,
            color: color,
            size: 20,
          ),
        ),
        title: Text(tx.title, style: const TextStyle(fontWeight: FontWeight.w600, fontSize: 14)),
        subtitle: Text(
          isCash ? '💵 Cash • ${tx.subAccount}' : '💳 Cashless • ${tx.subAccount}',
          style: TextStyle(
            fontSize: 11,
            color: isCash ? const Color(0xFF0288D1) : const Color(0xFF7C3AED),
            fontWeight: FontWeight.w500,
          ),
        ),
        trailing: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          crossAxisAlignment: CrossAxisAlignment.end,
          children: [
            Text(
              '$sign${formatRupiah(tx.amount)}',
              style: TextStyle(fontWeight: FontWeight.bold, color: color, fontSize: 13),
            ),
            Text(
              tx.category,
              style: const TextStyle(fontSize: 10, color: Colors.grey),
            ),
          ],
        ),
      ),
    );
  }
}

// ----------------------------------------------------------------------------
// MODAL ADD / EDIT TRANSACTION
// ----------------------------------------------------------------------------

class AddEditTransactionModal extends StatefulWidget {
  final TransactionModel? existingTx;
  final Function(TransactionModel) onSave;
  final Function(String) onDelete;

  const AddEditTransactionModal({
    super.key,
    this.existingTx,
    required this.onSave,
    required this.onDelete,
  });

  @override
  State<AddEditTransactionModal> createState() => _AddEditTransactionModalState();
}

class _AddEditTransactionModalState extends State<AddEditTransactionModal> {
  late TransactionType _type;
  late AccountType _accountType;
  late String _subAccount;
  late String _category;
  late TextEditingController _titleController;
  late TextEditingController _amountController;
  late TextEditingController _noteController;

  @override
  void initState() {
    super.initState();
    final tx = widget.existingTx;
    _type = tx?.type ?? TransactionType.expense;
    _accountType = tx?.accountType ?? AccountType.cashless;
    _subAccount = tx?.subAccount ?? (_accountType == AccountType.cash ? 'Dompet Tunai' : 'QRIS / Digital');
    _category = tx?.category ?? (_type == TransactionType.income ? 'Gaji' : 'Makanan & Minuman');
    _titleController = TextEditingController(text: tx?.title ?? '');
    _amountController = TextEditingController(text: tx != null ? tx.amount.toStringAsFixed(0) : '');
    _noteController = TextEditingController(text: tx?.note ?? '');
  }

  @override
  void dispose() {
    _titleController.dispose();
    _amountController.dispose();
    _noteController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final isEditing = widget.existingTx != null;

    return Padding(
      padding: EdgeInsets.only(
        left: 20,
        right: 20,
        top: 20,
        bottom: MediaQuery.of(context).viewInsets.bottom + 20,
      ),
      child: SingleChildScrollView(
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          mainAxisSize: MainAxisSize.min,
          children: [
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Text(
                  isEditing ? 'Edit Transaksi' : 'Catat Transaksi Baru',
                  style: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
                ),
                if (isEditing)
                  IconButton(
                    icon: const Icon(Icons.delete, color: Colors.red),
                    onPressed: () {
                      widget.onDelete(widget.existingTx!.id);
                      Navigator.pop(context);
                    },
                  ),
              ],
            ),
            const SizedBox(height: 16),

            // Segmented Type Selector
            SegmentedButton<TransactionType>(
              segments: const [
                ButtonSegment(value: TransactionType.expense, label: Text('Pengeluaran')),
                ButtonSegment(value: TransactionType.income, label: Text('Pemasukan')),
                ButtonSegment(value: TransactionType.transfer, label: Text('Transfer')),
              ],
              selected: {_type},
              onSelectionChanged: (newVal) {
                setState(() => _type = newVal.first);
              },
            ),
            const SizedBox(height: 16),

            // Nominal
            TextField(
              controller: _amountController,
              keyboardType: TextInputType.number,
              decoration: const InputDecoration(
                labelText: 'Nominal (Rp)',
                prefixText: 'Rp ',
                border: OutlineInputBorder(borderRadius: BorderRadius.all(Radius.circular(12))),
              ),
            ),
            const SizedBox(height: 12),

            // Cash vs Cashless Selector
            Row(
              children: [
                Expanded(
                  child: ChoiceChip(
                    label: const Text('💵 Cash (Tunai)'),
                    selected: _accountType == AccountType.cash,
                    onSelected: (val) {
                      if (val) {
                        setState(() {
                          _accountType = AccountType.cash;
                          _subAccount = 'Dompet Tunai';
                        });
                      }
                    },
                  ),
                ),
                const SizedBox(width: 8),
                Expanded(
                  child: ChoiceChip(
                    label: const Text('💳 Cashless (Non-Tunai)'),
                    selected: _accountType == AccountType.cashless,
                    onSelected: (val) {
                      if (val) {
                        setState(() {
                          _accountType = AccountType.cashless;
                          _subAccount = 'QRIS / Digital';
                        });
                      }
                    },
                  ),
                ),
              ],
            ),
            const SizedBox(height: 12),

            // Judul
            TextField(
              controller: _titleController,
              decoration: const InputDecoration(
                labelText: 'Judul / Keterangan',
                border: OutlineInputBorder(borderRadius: BorderRadius.all(Radius.circular(12))),
              ),
            ),
            const SizedBox(height: 16),

            // Simpan Button
            SizedBox(
              width: double.infinity,
              height: 48,
              child: FilledButton(
                style: FilledButton.styleFrom(
                  backgroundColor: const Color(0xFF00875A),
                  shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
                ),
                onPressed: () {
                  final amount = double.tryParse(_amountController.text) ?? 0;
                  if (amount <= 0) return;

                  final tx = TransactionModel(
                    id: widget.existingTx?.id ?? DateTime.now().millisecondsSinceEpoch.toString(),
                    title: _titleController.text.isNotEmpty ? _titleController.text : _category,
                    amount: amount,
                    type: _type,
                    accountType: _accountType,
                    subAccount: _subAccount,
                    category: _category,
                    date: widget.existingTx?.date ?? DateTime.now(),
                    note: _noteController.text,
                  );

                  widget.onSave(tx);
                  Navigator.pop(context);
                },
                child: const Text('Simpan Transaksi', style: TextStyle(fontWeight: FontWeight.bold)),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
