package com.balu.policymate.services;

import android.content.Context;

import com.balu.policymate.models.Agent;
import com.balu.policymate.repositories.AgentRepository;
import com.balu.policymate.utils.PasswordUtils;
import com.balu.policymate.utils.SessionManager;

public class AuthService {

    private final AgentRepository agentRepository;
    private final SessionManager sessionManager;

    public AuthService(Context context) {

        agentRepository = new AgentRepository(context);
        sessionManager = new SessionManager(context);
    }

    public boolean registerAgent(
            String name,
            String email,
            String password,
            String mobile
    ) {

        if (agentRepository.emailExists(email)) {
            return false;
        }

        String passwordHash =
                PasswordUtils.hashPassword(password);

        Agent agent = new Agent(
                name,
                email,
                passwordHash,
                mobile
        );

        long agentId =
                agentRepository.insertAgent(agent);

        return agentId != -1;
    }

    public boolean loginAgent(
            String email,
            String password
    ) {

        Agent agent =
                agentRepository.getAgentByEmail(email);

        if (agent == null) {
            return false;
        }

        boolean passwordCorrect =
                PasswordUtils.verifyPassword(
                        password,
                        agent.getPasswordHash()
                );

        if (!passwordCorrect) {
            return false;
        }

        sessionManager.createSession(
                agent.getId(),
                agent.getName(),
                agent.getEmail()
        );

        return true;
    }

    public void logout() {
        sessionManager.logout();
    }

    public boolean isLoggedIn() {
        return sessionManager.isLoggedIn();
    }
}