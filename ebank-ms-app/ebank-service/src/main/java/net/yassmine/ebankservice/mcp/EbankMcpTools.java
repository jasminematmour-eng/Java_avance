package net.yassmine.ebankservice.mcp;

import net.yassmine.ebankservice.entities.BankAccount;
import net.yassmine.ebankservice.services.EbankService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EbankMcpTools {
    private final EbankService service;

    public EbankMcpTools(EbankService service) {
        this.service = service;
    }

    @McpTool(description = "Liste tous les comptes bancaires")
    public List<BankAccount> getAllBankAccounts() {
        return service.getAllBankAccounts();
    }

    @McpTool(description = "Détail d'un compte par son id")
    public BankAccount getBankAccountById(@McpToolParam(description = "Id du compte") String id) {
        return service.getBankAccountById(id);
    }

    @McpTool(description = "Comptes d'un client")
    public List<BankAccount> getAccountsByCustomerId(@McpToolParam(description = "Id du client") Long customerId) {
        return service.getAccountsByCustomerId(customerId);
    }
}
