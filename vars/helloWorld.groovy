// function name = helloWorld()

def call() {
    sh """
    whoami
    curl ifconfig.me
    echo "Welcome to jenkins Shared Liabrary"
    """
}