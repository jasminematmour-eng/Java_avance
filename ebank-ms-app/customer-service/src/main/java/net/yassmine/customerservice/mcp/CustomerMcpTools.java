package net.yassmine.customerservice.mcp;

import net.yassmine.customerservice.entities.Customer;
import net.yassmine.customerservice.service.CustomerService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CustomerMcpTools {
    private final CustomerService service;

    public CustomerMcpTools(CustomerService service) {
        this.service = service;
    }

    @McpTool(description = "Liste tous les clients")
    public List<Customer> getAllCustomers() {
        return service.getAllCustomers();
    }

    @McpTool(description = "Détail d'un client par son id")
    public Customer getCustomerById(@McpToolParam(description = "Id du client") Long id) {
        return service.findCustomerById(id);
    }
}
