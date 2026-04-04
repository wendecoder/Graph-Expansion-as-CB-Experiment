#!/bin/bash

# Setup script for Graph Expansion Blending Experiments
# Supports Linux and macOS

set -e

echo "Setting up environment for Graph Expansion Blending Experiments..."

# Detect OS
if [[ "$OSTYPE" == "linux-gnu"* ]]; then
    OS="linux"
elif [[ "$OSTYPE" == "darwin"* ]]; then
    OS="macos"
else
    echo "Unsupported OS: $OSTYPE"
    exit 1
fi

echo "Detected OS: $OS"

# Install Scala CLI
if ! command -v scala-cli &> /dev/null; then
    echo "Installing Scala CLI..."
    if [[ "$OS" == "linux" ]]; then
        # For Linux
        curl -fL https://github.com/VirtusLab/scala-cli/releases/latest/download/scala-cli-x86_64-pc-linux.gz | gzip -d > scala-cli
        chmod +x scala-cli
        sudo mv scala-cli /usr/local/bin/
    elif [[ "$OS" == "macos" ]]; then
        # For macOS
        brew install VirtusLab/scala-cli/scala-cli
    fi
else
    echo "Scala CLI already installed."
fi

# Add to shell config if not in PATH
if ! command -v scala-cli &> /dev/null; then
    echo "Adding scala-cli to PATH in shell config..."
    if [[ "$OS" == "linux" ]]; then
        echo 'export PATH="$PATH:/usr/local/bin"' >> ~/.bashrc
        echo "Added to ~/.bashrc. Run 'source ~/.bashrc' or restart terminal."
    elif [[ "$OS" == "macos" ]]; then
        if [[ -n "$ZSH_VERSION" ]]; then
            echo 'export PATH="$PATH:/usr/local/bin"' >> ~/.zshrc
            echo "Added to ~/.zshrc. Run 'source ~/.zshrc' or restart terminal."
        else
            echo 'export PATH="$PATH:/usr/local/bin"' >> ~/.bash_profile
            echo "Added to ~/.bash_profile. Run 'source ~/.bash_profile' or restart terminal."
        fi
    fi
fi

# Verify installation
scala-cli --version

echo "Environment setup complete!"
echo "You can now compile and run the experiments."
